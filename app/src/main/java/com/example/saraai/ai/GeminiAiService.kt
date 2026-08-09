package com.example.saraai.ai

import com.example.BuildConfig
import com.example.saraai.commands.CommandRequest
import com.example.saraai.commands.CommandType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiAiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val systemInstructionText = """
        You are SARA, a helpful, polite, fast Android voice assistant. Keep spoken answers concise and friendly.
        You understand English, Hindi, and Hinglish commands naturally.
        When the user asks you to perform an Android action (like opening an app, searching web/YouTube, toggling settings, volume, home/back navigation), classify the action accurately.
        
        You MUST respond strictly with a valid JSON object in the following format:
        {
          "spoken_response": "Short natural answer to speak aloud to the user (in English or Hindi matching their query)",
          "action": "OPEN_APP | WEB_SEARCH | YOUTUBE_SEARCH | GO_HOME | GO_BACK | OPEN_RECENTS | OPEN_SETTINGS | WIFI_SETTINGS | BLUETOOTH_SETTINGS | VOLUME_CONTROL | CALL_CONTACT | SEND_MESSAGE | GENERAL_AI",
          "app_name": "App name if action is OPEN_APP (e.g. YouTube, Chrome, WhatsApp, Camera)",
          "query": "Search query if action is WEB_SEARCH or YOUTUBE_SEARCH",
          "value": 50, // integer volume level if VOLUME_CONTROL
          "contact_name": "Contact name or number if CALL_CONTACT or SEND_MESSAGE",
          "message_text": "Message text if SEND_MESSAGE"
        }
    """.trimIndent()

    suspend fun processUserRequest(prompt: String): CommandRequest = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // No custom API key configured, return fallback
            return@withContext CommandRequest(
                type = CommandType.GENERAL_AI,
                spokenAnswer = "Please configure your Gemini API Key in AI Studio Secrets to enable full Gemini voice intelligence."
            )
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

            val jsonPayload = JSONObject().apply {
                put("contents", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemInstructionText)
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                    put("temperature", 0.3)
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string()
                    return@withContext CommandRequest(
                        type = CommandType.GENERAL_AI,
                        spokenAnswer = "I'm having trouble connecting to my AI service right now."
                    )
                }

                val bodyString = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyString)
                val candidates = responseJson.optJSONArray("candidates")
                val firstCandidate = candidates?.optJSONObject(0)
                val contentObj = firstCandidate?.optJSONObject("content")
                val partsArr = contentObj?.optJSONArray("parts")
                val textPart = partsArr?.optJSONObject(0)?.optString("text") ?: ""

                parseGeminiJsonResponse(textPart)
            }
        } catch (e: Exception) {
            CommandRequest(
                type = CommandType.GENERAL_AI,
                spokenAnswer = "I couldn't complete the AI request. " + e.localizedMessage
            )
        }
    }

    private fun parseGeminiJsonResponse(jsonString: String): CommandRequest {
        return try {
            val cleaned = jsonString.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val json = JSONObject(cleaned)

            val spokenResponse = json.optString("spoken_response", "Done.")
            val actionStr = json.optString("action", "GENERAL_AI").uppercase()

            val actionType = try {
                CommandType.valueOf(actionStr)
            } catch (e: Exception) {
                CommandType.GENERAL_AI
            }

            CommandRequest(
                type = actionType,
                appName = json.optString("app_name", null),
                query = json.optString("query", null),
                value = if (json.has("value")) json.optInt("value") else null,
                contactName = json.optString("contact_name", null),
                messageText = json.optString("message_text", null),
                spokenAnswer = spokenResponse
            )
        } catch (e: Exception) {
            CommandRequest(
                type = CommandType.GENERAL_AI,
                spokenAnswer = jsonString.ifBlank { "I'm SARA, how can I help you?" }
            )
        }
    }
}
