package com.reeman.docent.comm

import android.content.Context
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import org.eclipse.paho.client.mqttv3.*
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import java.text.SimpleDateFormat
import java.util.*

class MqttManager(private val context: Context) {

    private var mqttClient: MqttClient? = null

    private val _messages = MutableSharedFlow<String>(replay = 100)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _connectionState = MutableStateFlow(false)
    val connectionState: StateFlow<Boolean> = _connectionState.asStateFlow()

    private val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    // Topics based on REEMAN MQTT documentation
    companion object {
        const val TOPIC_HEARTBEAT = "/\$iot/device/heartbeat"
        const val TOPIC_POINTS_REQUEST = "/\$iot/device/points/request"
        const val TOPIC_POINTS_RESPONSE = "/\$iot/device/points/response"
        const val TOPIC_TASK_PUBLISH = "/\$iot/device/task/publish"
        const val TOPIC_TASK_RESPONSE = "/\$iot/device/task/response"
        const val TOPIC_STATUS = "/\$iot/device/status"
        // Custom topics for docent bot
        const val TOPIC_HELP = "docentbot/help"
        const val TOPIC_DEBUG = "docentbot/debug"
    }

    // Separate flow for help messages
    private val _helpMessages = MutableSharedFlow<String>(replay = 100)
    val helpMessages: SharedFlow<String> = _helpMessages.asSharedFlow()

    suspend fun connect(broker: String, port: Int) {
        try {
            val serverUri = "tcp://$broker:$port"
            val clientId = "docent_app_${System.currentTimeMillis()}"

            mqttClient = MqttClient(serverUri, clientId, MemoryPersistence())

            val options = MqttConnectOptions().apply {
                isCleanSession = true
                connectionTimeout = 10
                keepAliveInterval = 60
                isAutomaticReconnect = true
            }

            mqttClient?.setCallback(object : MqttCallback {
                override fun connectionLost(cause: Throwable?) {
                    _connectionState.value = false
                    logMessage("Connection lost: ${cause?.message}")
                }

                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    val payload = message?.payload?.toString(Charsets.UTF_8) ?: ""
                    logMessage("[$topic] $payload")
                    // Handle help messages separately
                    if (topic == TOPIC_HELP) {
                        val timestamp = dateFormat.format(Date())
                        _helpMessages.tryEmit("[$timestamp] $payload")
                    }
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) {
                    logMessage("Message delivered")
                }
            })

            mqttClient?.connect(options)
            _connectionState.value = true
            logMessage("Connected to $serverUri")

            // Subscribe to relevant topics
            subscribeToTopics()

        } catch (e: MqttException) {
            _connectionState.value = false
            logMessage("Connection failed: ${e.message}")
        }
    }

    private suspend fun subscribeToTopics() {
        try {
            val topics = arrayOf(
                TOPIC_HEARTBEAT,
                TOPIC_POINTS_RESPONSE,
                TOPIC_TASK_RESPONSE,
                TOPIC_STATUS,
                TOPIC_HELP
            )

            topics.forEach { topic ->
                mqttClient?.subscribe(topic, 1)
                logMessage("Subscribed to $topic")
            }
        } catch (e: MqttException) {
            logMessage("Subscribe failed: ${e.message}")
        }
    }

    fun disconnect() {
        try {
            mqttClient?.disconnect()
            mqttClient?.close()
            mqttClient = null
            _connectionState.value = false
            logMessage("Disconnected")
        } catch (e: MqttException) {
            logMessage("Disconnect error: ${e.message}")
        }
    }

    suspend fun requestStatus() {
        try {
            // Request points list
            val pointsRequest = """{"action":"get_points"}"""
            publish(TOPIC_POINTS_REQUEST, pointsRequest)
            logMessage("Requested points list")

            // Request general status
            val statusRequest = """{"action":"get_status"}"""
            publish(TOPIC_STATUS, statusRequest)
            logMessage("Requested AMR status")

        } catch (e: Exception) {
            logMessage("Status request failed: ${e.message}")
        }
    }

    private fun publish(topic: String, payload: String) {
        try {
            val message = MqttMessage(payload.toByteArray())
            message.qos = 1
            mqttClient?.publish(topic, message)
            logMessage("Published to $topic: $payload")
        } catch (e: MqttException) {
            logMessage("Publish failed: ${e.message}")
        }
    }

    private fun logMessage(message: String) {
        val timestamp = dateFormat.format(Date())
        _messages.tryEmit("[$timestamp] $message")
    }

    // Publish debug message to docentbot/debug topic
    fun publishDebug(debugMessage: String) {
        try {
            if (mqttClient?.isConnected == true) {
                val timestamp = dateFormat.format(Date())
                val payload = "[$timestamp] $debugMessage"
                val message = MqttMessage(payload.toByteArray())
                message.qos = 1
                mqttClient?.publish(TOPIC_DEBUG, message)
            }
        } catch (e: MqttException) {
            // Silently fail - don't log to avoid infinite loop
        }
    }

    fun isConnected(): Boolean = mqttClient?.isConnected == true
}
