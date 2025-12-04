package com.reeman.docent.comm

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Base64
import com.reeman.docent.data.GoogleTtsVoice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class GoogleCloudTtsManager {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private var mediaPlayer: MediaPlayer? = null
    private var onSpeakingStart: (() -> Unit)? = null
    private var onSpeakingEnd: (() -> Unit)? = null
    private var onError: ((String) -> Unit)? = null

    fun setCallbacks(
        onStart: () -> Unit,
        onEnd: () -> Unit,
        onError: (String) -> Unit
    ) {
        this.onSpeakingStart = onStart
        this.onSpeakingEnd = onEnd
        this.onError = onError
    }

    suspend fun synthesizeAndPlay(
        text: String,
        apiKey: String,
        voice: GoogleTtsVoice,
        speakingRate: Float = 1.0f,
        cacheDir: File
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Stop any current playback
            stopPlaying()

            // Build the request JSON
            val requestJson = JSONObject().apply {
                put("input", JSONObject().apply {
                    put("text", text)
                })
                put("voice", JSONObject().apply {
                    put("languageCode", "ko-KR")
                    put("name", voice.voiceId)
                    put("ssmlGender", voice.gender)
                })
                put("audioConfig", JSONObject().apply {
                    put("audioEncoding", "MP3")
                    put("speakingRate", speakingRate.coerceIn(0.25f, 4.0f))
                    put("pitch", 0.0)
                })
            }

            val requestBody = requestJson.toString()
                .toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url("https://texttospeech.googleapis.com/v1/text:synthesize?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "Unknown error"
                return@withContext Result.failure(Exception("API error ${response.code}: $errorBody"))
            }

            val responseBody = response.body?.string()
                ?: return@withContext Result.failure(Exception("Empty response"))

            val responseJson = JSONObject(responseBody)
            val audioContent = responseJson.getString("audioContent")

            // Decode base64 audio content
            val audioBytes = Base64.decode(audioContent, Base64.DEFAULT)

            // Save to temp file
            val tempFile = File(cacheDir, "tts_audio_${System.currentTimeMillis()}.mp3")
            FileOutputStream(tempFile).use { it.write(audioBytes) }

            // Play the audio
            withContext(Dispatchers.Main) {
                playAudioFile(tempFile)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            onError?.invoke(e.message ?: "Unknown error")
            Result.failure(e)
        }
    }

    private fun playAudioFile(file: File) {
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(file.absolutePath)

                setOnPreparedListener { mp ->
                    onSpeakingStart?.invoke()
                    mp.start()
                }

                setOnCompletionListener { mp ->
                    onSpeakingEnd?.invoke()
                    mp.release()
                    if (mediaPlayer == mp) {
                        mediaPlayer = null
                    }
                    // Clean up temp file
                    file.delete()
                }

                setOnErrorListener { mp, what, extra ->
                    onError?.invoke("MediaPlayer error: what=$what, extra=$extra")
                    onSpeakingEnd?.invoke()
                    mp.release()
                    if (mediaPlayer == mp) {
                        mediaPlayer = null
                    }
                    file.delete()
                    true
                }

                prepareAsync()
            }
        } catch (e: Exception) {
            onError?.invoke("Failed to play audio: ${e.message}")
            onSpeakingEnd?.invoke()
            file.delete()
        }
    }

    fun stopPlaying() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.stop()
                }
                mp.release()
            }
            mediaPlayer = null
            onSpeakingEnd?.invoke()
        } catch (e: Exception) {
            // Ignore cleanup errors
        }
    }

    fun isPlaying(): Boolean {
        return try {
            mediaPlayer?.isPlaying == true
        } catch (e: Exception) {
            false
        }
    }
}
