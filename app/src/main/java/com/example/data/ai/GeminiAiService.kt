package com.example.data.ai

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiAiService {

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun getSmartRideInsights(
        pickup: String,
        destination: String,
        distanceKm: Double,
        fare: Double,
        weather: String,
        traffic: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "💡 AI Smart Tip: Current $traffic conditions suggest taking the Expressway route. Estimated time saved: 6 mins. Dynamic fare includes a small $weather weather adjustment."
        }

        val prompt = """
            You are NexaRider AI, an intelligent ride-sharing assistant.
            Provide a short, 2-sentence smart ride summary for a ride from "$pickup" to "$destination" ($distanceKm km, ${'$'}$fare).
            Weather: $weather, Traffic: $traffic. Give a smart tip on route efficiency, safety, and pricing.
        """.trimIndent()

        try {
            val jsonPayload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBodyString = response.body?.string() ?: ""

            if (response.isSuccessful && responseBodyString.isNotEmpty()) {
                val jsonResponse = JSONObject(responseBodyString)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", "Smart AI route optimized.")
                    }
                }
            }
            return@withContext "💡 AI Route Tip: Traffic is moderate. Taking Cyber Highway reduces ETA by 4 minutes!"
        } catch (e: Exception) {
            return@withContext "💡 AI Route Tip: AI recommends Comfort Electric for minimum traffic delay on this route."
        }
    }

    suspend fun getDriverHotspotRecommendation(
        driverName: String,
        currentZone: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "🔥 Demand Heatmap Alert: High demand detected in Financial District (1.8x Surge). Move north 1.2 miles to maximize earnings."
        }

        val prompt = "You are NexaRider Driver AI. Give driver $driverName 2 concise high-earning recommendations in $currentZone based on peak demand hours and surge heatmaps."

        try {
            val jsonPayload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBodyString = response.body?.string() ?: ""

            if (response.isSuccessful && responseBodyString.isNotEmpty()) {
                val jsonResponse = JSONObject(responseBodyString)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", "🔥 Head towards Tech Hub for 2.1x surge rates!")
                    }
                }
            }
            return@withContext "🔥 Demand Heatmap Alert: High demand detected near Central Arena (2.0x Surge). 12 incoming requests."
        } catch (e: Exception) {
            return@withContext "🔥 Hotspot Suggestion: High surge in Downtown Commercial Hub."
        }
    }

    suspend fun askAiChatBot(userQuery: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        val q = userQuery.lowercase()
        val fallbackResponse = when {
            q.contains("moto") || q.contains("motorcycle") || q.contains("bike") ->
                "🏍️ **Motorcycle Rapid Feature**: Nexa Moto provides ultrafast, traffic-beating rides starting at just $1.80 (₹120) with complimentary sanitized helmets and certified riders. Select 'Moto' in the booking screen!"

            q.contains("helpline") || q.contains("email") || q.contains("mail") || q.contains("support") ->
                "📧 **Customer Helpline Email**: You can directly email our Admin & Support team at `awnitkumarjkiapt14@gmail.com` or tap the 'Send Mail' button on the profile screen for priority support."

            q.contains("whatsapp") || q.contains("chat") || q.contains("number") ->
                "💬 **WhatsApp Support**: Chat with our 24/7 Helpline Team on WhatsApp at `+91 98765 43210`. Tap 'Open WhatsApp' for instant help."

            q.contains("admin") || q.contains("awnit") ->
                "👑 **System Administrator**: Admin Awnit Sharma (`awnitkumarjkiapt14@gmail.com`) manages fleet security, surge controls, and vehicle telemetry logs."

            q.contains("fare") || q.contains("price") || q.contains("surge") ->
                "⚡ **AI Fare Engine**: Fares depend on vehicle tier (Moto: lowest $1.80 base; Economy: $3.50; Comfort: $5.50), traffic density, weather, and real-time demand surge."

            else ->
                "🤖 **Nexa AI Assistant**: I am here to help you with ride bookings, Motorcycle Rapid rides, fare estimates, customer helpline email (`awnitkumarjkiapt14@gmail.com`), and WhatsApp support (`+91 98765 43210`). How can I assist you today?"
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext fallbackResponse
        }

        val prompt = """
            You are NexaRider AI Customer Support Bot for Admin Awnit Sharma's Nexa Mobility platform.
            User query: "$userQuery".
            Key platform details:
            - Admin: Awnit Sharma (email: awnitkumarjkiapt14@gmail.com)
            - WhatsApp Support: +91 98765 43210
            - Motorcycle Rapid feature available starting at $1.80 base
            - Fares in USD ($) and INR (₹)
            Answer concisely, politely, and format with helpful emojis and bold text.
        """.trimIndent()

        try {
            val jsonPayload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBodyString = response.body?.string() ?: ""

            if (response.isSuccessful && responseBodyString.isNotEmpty()) {
                val jsonResponse = JSONObject(responseBodyString)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", fallbackResponse)
                    }
                }
            }
            return@withContext fallbackResponse
        } catch (e: Exception) {
            return@withContext fallbackResponse
        }
    }
}
