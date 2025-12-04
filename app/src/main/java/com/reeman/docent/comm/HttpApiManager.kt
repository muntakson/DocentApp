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

class HttpApiManager {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    suspend fun getStatus(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val statusResult = StringBuilder()

            // Get version
            try {
                val versionUrl = "http://$ipAddress/reeman/current_version"
                val versionResponse = makeGetRequest(versionUrl)
                statusResult.append("=== Version ===\n")
                statusResult.append(formatJson(versionResponse))
                statusResult.append("\n\n")
            } catch (e: Exception) {
                statusResult.append("=== Version ===\nError: ${e.message}\n\n")
            }

            // Get pose (position)
            try {
                val poseUrl = "http://$ipAddress/reeman/pose"
                val poseResponse = makeGetRequest(poseUrl)
                statusResult.append("=== Pose ===\n")
                statusResult.append(formatJson(poseResponse))
                statusResult.append("\n\n")
            } catch (e: Exception) {
                statusResult.append("=== Pose ===\nError: ${e.message}\n\n")
            }

            // Get mode
            try {
                val modeUrl = "http://$ipAddress/reeman/get_mode"
                val modeResponse = makeGetRequest(modeUrl)
                statusResult.append("=== Mode ===\n")
                statusResult.append(formatJson(modeResponse))
                statusResult.append("\n\n")
            } catch (e: Exception) {
                statusResult.append("=== Mode ===\nError: ${e.message}\n\n")
            }

            // Get battery/power info
            try {
                val batteryUrl = "http://$ipAddress/reeman/base_encode"
                val batteryResponse = makeGetRequest(batteryUrl)
                statusResult.append("=== Battery ===\n")
                statusResult.append(formatJson(batteryResponse))
                statusResult.append("\n\n")
            } catch (e: Exception) {
                statusResult.append("=== Battery ===\nError: ${e.message}\n\n")
            }

            // Get hostname
            try {
                val hostnameUrl = "http://$ipAddress/reeman/hostname"
                val hostnameResponse = makeGetRequest(hostnameUrl)
                statusResult.append("=== Hostname ===\n")
                statusResult.append(formatJson(hostnameResponse))
                statusResult.append("\n\n")
            } catch (e: Exception) {
                statusResult.append("=== Hostname ===\nError: ${e.message}\n\n")
            }

            // Get speed
            try {
                val speedUrl = "http://$ipAddress/reeman/speed"
                val speedResponse = makeGetRequest(speedUrl)
                statusResult.append("=== Speed ===\n")
                statusResult.append(formatJson(speedResponse))
            } catch (e: Exception) {
                statusResult.append("=== Speed ===\nError: ${e.message}")
            }

            Result.success(statusResult.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPose(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/reeman/pose"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBattery(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/reeman/base_encode"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMode(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/reeman/get_mode"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun navigateToPoint(ipAddress: String, pointName: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/nav?point=$pointName"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun stopNavigation(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/stop"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Navigate to point by name (POST method)
    suspend fun navigateToPointByName(ipAddress: String, pointName: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/nav_name"
            val body = """{"point":"$pointName"}"""
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Cancel current navigation
    suspend fun cancelNavigation(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/cancel_goal"
            val body = "{}"
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get navigation status
    suspend fun getNavStatus(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/reeman/nav_status"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Navigation charging command
    // type=0: Direct docking with charging pile
    // type=1: Cancel docking
    // type=2: Navigate to charging pile location and start charging
    suspend fun chargeAtPoint(ipAddress: String, pointName: String, chargeType: Int = 2): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/charge"
            val body = """{"type":$chargeType,"point":"$pointName"}"""
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Cancel charging
    suspend fun cancelCharging(ipAddress: String, pointName: String): Result<String> =
        chargeAtPoint(ipAddress, pointName, 1)

    // Movement/Jog commands
    suspend fun sendSpeed(ipAddress: String, vx: Double, vth: Double): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/speed"
            val body = """{"vx":$vx,"vth":$vth}"""
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun moveForward(ipAddress: String): Result<String> = sendSpeed(ipAddress, 0.3, 0.0)
    suspend fun moveBackward(ipAddress: String): Result<String> = sendSpeed(ipAddress, -0.3, 0.0)
    suspend fun turnLeft(ipAddress: String): Result<String> = sendSpeed(ipAddress, 0.0, 0.5)
    suspend fun turnRight(ipAddress: String): Result<String> = sendSpeed(ipAddress, 0.0, -0.5)
    suspend fun stopMovement(ipAddress: String): Result<String> = sendSpeed(ipAddress, 0.0, 0.0)

    // Map commands
    suspend fun getMapList(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/reeman/history_map"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentMap(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/reeman/current_map"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMapData(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/reeman/map"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Export map - returns binary blob (PNG image)
    suspend fun exportMap(ipAddress: String, mapName: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/download/export_map"
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = """{"name":"$mapName"}""".toRequestBody(mediaType)
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("HTTP ${response.code}: ${response.message}")
                }
                val bytes = response.body?.bytes() ?: ByteArray(0)
                Result.success(bytes)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun applyMap(ipAddress: String, mapName: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/apply_map"
            val body = """{"name":"$mapName"}"""
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun renameMap(ipAddress: String, mapName: String, alias: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/rename_map"
            val body = """{"name":"$mapName","alias":"$alias"}"""
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMap(ipAddress: String, mapName: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/delete_map"
            val body = """{"name":"$mapName"}"""
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun trashMap(ipAddress: String, mapName: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/trash_map"
            val body = """{"name":"$mapName"}"""
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Scanning/Mapping mode commands
    // mode=1 for mapping mode, mode=2 for navigation mode, mode=3 for incremental mapping
    suspend fun setMode(ipAddress: String, mode: Int): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/set_mode"
            val body = """{"mode":$mode}"""
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveMap(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/save_map"
            val body = "{}"
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Save calibration point
    // type: delivery, normal, production, charge
    suspend fun savePoint(
        ipAddress: String,
        name: String,
        type: String,
        x: Double,
        y: Double,
        theta: Double
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/position"
            val body = """{"name":"$name","type":"$type","pose":{"x":$x,"y":$y,"theta":$theta}}"""
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get calibration positions list
    suspend fun getPositions(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/reeman/position"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get virtual walls (redlines/restrict layer)
    suspend fun getRestrictLayer(ipAddress: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/reeman/restrict_layer"
            val response = makeGetRequest(url)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Update virtual walls (redlines/restrict layer)
    // waypoints format: [{"pose":{"point1":{"x":1.1,"y":2.2},"point2":{"x":3.3,"y":4.4}}}]
    suspend fun updateRestrictLayer(
        ipAddress: String,
        waypoints: List<Pair<Pair<Double, Double>, Pair<Double, Double>>>
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$ipAddress/cmd/restrict_layer"
            val waypointsJson = waypoints.joinToString(",") { (p1, p2) ->
                """{"pose":{"point1":{"x":${p1.first},"y":${p1.second}},"point2":{"x":${p2.first},"y":${p2.second}}}}"""
            }
            val body = """{"waypoints":[$waypointsJson]}"""
            val response = makePostRequest(url, body)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get realtime SLAM map image by fetching map data and then the image_url
    suspend fun getRealtimeMap(ipAddress: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            // Step 1: Get map data which contains image_url
            val mapDataUrl = "http://$ipAddress/reeman/map"
            val mapDataRequest = Request.Builder()
                .url(mapDataUrl)
                .get()
                .build()

            val mapDataJson = client.newCall(mapDataRequest).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("HTTP ${response.code}: ${response.message}")
                }
                response.body?.string() ?: ""
            }

            // Step 2: Parse JSON to get image_url
            val jsonObject = gson.fromJson(mapDataJson, JsonObject::class.java)
            val imageUrl = jsonObject.get("image_url")?.asString
                ?: throw Exception("No image_url in map data")

            // Step 3: Handle base64 data URL or HTTP URL
            if (imageUrl.startsWith("data:image/png;base64,")) {
                // Decode base64 data URL
                val base64Data = imageUrl.removePrefix("data:image/png;base64,")
                val bytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                Result.success(bytes)
            } else if (imageUrl.startsWith("data:image/")) {
                // Handle other image formats
                val commaIndex = imageUrl.indexOf(",")
                if (commaIndex > 0) {
                    val base64Data = imageUrl.substring(commaIndex + 1)
                    val bytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                    Result.success(bytes)
                } else {
                    throw Exception("Invalid data URL format")
                }
            } else {
                // Fetch from HTTP URL
                val fullImageUrl = when {
                    imageUrl.startsWith("http://") || imageUrl.startsWith("https://") -> imageUrl
                    imageUrl.startsWith("//") -> "http:$imageUrl"
                    imageUrl.startsWith("/") -> "http://$ipAddress$imageUrl"
                    else -> "http://$ipAddress/$imageUrl"
                }

                val imageRequest = Request.Builder()
                    .url(fullImageUrl)
                    .get()
                    .build()

                client.newCall(imageRequest).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw Exception("Image HTTP ${response.code}: ${response.message}")
                    }
                    val bytes = response.body?.bytes() ?: ByteArray(0)
                    Result.success(bytes)
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("${e.message}"))
        }
    }

    private fun makeGetRequest(url: String): String {
        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("HTTP ${response.code}: ${response.message}")
            }
            return response.body?.string() ?: ""
        }
    }

    private fun makePostRequest(url: String, jsonBody: String): String {
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = jsonBody.toRequestBody(mediaType)
        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("HTTP ${response.code}: ${response.message}")
            }
            return response.body?.string() ?: ""
        }
    }

    private fun formatJson(json: String): String {
        return try {
            val jsonObject = gson.fromJson(json, JsonObject::class.java)
            gson.newBuilder().setPrettyPrinting().create().toJson(jsonObject)
        } catch (e: Exception) {
            json
        }
    }
}
