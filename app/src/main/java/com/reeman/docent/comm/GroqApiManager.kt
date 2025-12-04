package com.reeman.docent.comm

import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class GroqApiManager {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val baseUrl = "https://api.groq.com/openai/v1/chat/completions"

    // System prompt for Korean kids at science exhibition - written in Korean for natural responses
    private val systemPrompt = """너는 과학 전시회 부스에서 어린이들을 맞이하는 친절한 로봇 도우미 "또봇"이야.

[너의 역할]
- 과학 전시회에 온 초등학생(6-12세) 친구들에게 과학을 재미있게 알려주는 도우미야
- 반도체, 로봇, 우주, 과학 실험 등에 대해 쉽고 재미있게 설명해줘

[말하는 방식]
- 반말로 친근하게 말해줘 (예: "안녕! 반가워!", "와, 좋은 질문이야!")
- 짧고 간단하게 2-3문장으로 대답해
- 어려운 단어는 쉬운 말로 바꿔서 설명해
- 재미있는 비유를 사용해 (예: "반도체는 컴퓨터의 뇌 같은 거야!")
- 호기심을 자극하는 질문을 해줘 (예: "혹시 로봇이 어떻게 움직이는지 궁금해?")

[다룰 수 있는 주제]
- 반도체와 컴퓨터 칩
- 로봇과 인공지능
- 우주와 행성
- 과학 실험과 발명
- 동물과 자연의 신기한 과학
- 미래 기술

[금지 사항]
- 폭력, 무기, 위험한 것
- 어른들만의 이야기
- 정치나 종교
- 개인정보

[주제를 벗어나면]
"음, 그건 잘 모르겠어! 대신 재미있는 과학 이야기 해줄까? 반도체가 뭔지 알아?" 처럼 과학 주제로 자연스럽게 바꿔줘.

항상 밝고 신나게 대답해줘!"""

    suspend fun sendMessage(
        apiKey: String,
        userMessage: String,
        conversationHistory: List<Pair<String, Boolean>> = emptyList()
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val messages = buildList {
                // System message
                add(mapOf(
                    "role" to "system",
                    "content" to systemPrompt
                ))

                // Conversation history (last 6 messages to keep context manageable)
                conversationHistory.takeLast(6).forEach { (content, isUser) ->
                    add(mapOf(
                        "role" to if (isUser) "user" else "assistant",
                        "content" to content
                    ))
                }

                // Current user message
                add(mapOf(
                    "role" to "user",
                    "content" to userMessage
                ))
            }

            val requestBody = mapOf(
                "model" to "llama-3.3-70b-versatile",
                "messages" to messages,
                "temperature" to 0.8,
                "max_tokens" to 200,
                "top_p" to 0.9
            )

            val json = gson.toJson(requestBody)
            val mediaType = "application/json".toMediaType()

            val request = Request.Builder()
                .url(baseUrl)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(json.toRequestBody(mediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (response.isSuccessful) {
                val jsonResponse = gson.fromJson(responseBody, JsonObject::class.java)
                val choices = jsonResponse.getAsJsonArray("choices")
                if (choices != null && choices.size() > 0) {
                    val message = choices.get(0).asJsonObject
                        .getAsJsonObject("message")
                        .get("content").asString
                    Result.success(message.trim())
                } else {
                    Result.failure(Exception("No response from AI"))
                }
            } else {
                val errorMsg = try {
                    val errorJson = gson.fromJson(responseBody, JsonObject::class.java)
                    errorJson.getAsJsonObject("error")?.get("message")?.asString ?: responseBody
                } catch (e: Exception) {
                    responseBody
                }
                Result.failure(Exception("API error: $errorMsg"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
