package com.example.ai

import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONArray

object GeminiAssistant {

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    suspend fun generateAIResponse(prompt: String, systemInstructionText: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getRuleBasedFallback(prompt)
        }

        try {
            // Build JSON Request manually using standard org.json platform classes (zero external dependency!)
            val rootJson = JSONObject()
            
            // "contents" array
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", prompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            rootJson.put("contents", contentsArray)

            // Optional "systemInstruction"
            if (systemInstructionText != null) {
                val systemObj = JSONObject()
                val systemParts = JSONArray()
                val systemPart = JSONObject()
                systemPart.put("text", systemInstructionText)
                systemParts.put(systemPart)
                systemObj.put("parts", systemParts)
                rootJson.put("systemInstruction", systemObj)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = rootJson.toString().toRequestBody(mediaType)

            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .header("Content-Type", "application/json")
                .build()

            val response = okHttpClient.newCall(request).execute()
            val responseBodyString = response.body?.string() ?: ""

            if (response.isSuccessful && responseBodyString.isNotEmpty()) {
                val responseJson = JSONObject(responseBodyString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text") 
                            ?: "No response text"
                    }
                }
            }
            getRuleBasedFallback(prompt)
        } catch (e: Exception) {
            e.printStackTrace()
            getRuleBasedFallback(prompt)
        }
    }

    private fun getRuleBasedFallback(prompt: String): String {
        val lowercase = prompt.lowercase()
        return when {
            lowercase.contains("diet") || lowercase.contains("heal") || lowercase.contains("weight") -> {
                "🥗 **S.FOOD AI Healthy Assistant Guide:**\n\n" +
                "For a lighter diet, try our **Garden Party Pizza** (dense veggie toppings, high fiber) or our freshly steamed **Garlic Naan** paired with a salad.\n\n" +
                "• *Calorie Goal limit*: Skip cheesy dips.\n" +
                "• *Recommendation*: Sweet Tooth's sugar-free options or fresh fruits."
            }
            lowercase.contains("biryani") || lowercase.contains("rice") || lowercase.contains("indian") -> {
                "🍛 **S.FOOD AI Indian Feast Engine:**\n\n" +
                "Our customers' favorite is the **Premium Hyderabadi Chicken Biryani** from *Saffron Palace*. It has deep-rich spices and long basmati grain. Pair it with **Garlic Butter Naan** and buttery gravy for the absolute royal experience!"
            }
            lowercase.contains("burger") || lowercase.contains("fast") || lowercase.contains("fry") || lowercase.contains("fries") -> {
                "🍔 **S.FOOD AI Street food Guide:**\n\n" +
                "You must check out target favorites:\n" +
                "• **Cheesy Craft Beast Burger** from *Burger Craft & Co.* - it has thick cheddar and caramelized onions.\n" +
                "• Side it with **Salt & Pepper Peri-Peri Fries** for a perfect crispy crunch!"
            }
            lowercase.contains("sweet") || lowercase.contains("desert") || lowercase.contains("dessert") || lowercase.contains("cake") -> {
                "🍰 **S.FOOD AI Sweet Tooth Guide:**\n\n" +
                "Indulge in sweet luxury:\n" +
                "• Try the **Decadent Red Velvet Molten Cake** from *Sweet Tooth Patisserie* containing an oozing cocoa center.\n" +
                "• Or experience the creamy coffee espresso comfort of the **Tiramisu Deluxe Cup**!"
            }
            lowercase.contains("chinese") || lowercase.contains("noodle") || lowercase.contains("soup") -> {
                "🥢 **S.FOOD AI Chinese Bowl Guide:**\n\n" +
                "Enjoy authentic wok styles at *Dragon Wok*:\n" +
                "• Try **Hakka Hand-pulled Noodles** which have smoky vegetables and traditional dark soy glaze.\n" +
                "• Pair it with **Chilli Paneer Semi-Dry** for a hot kick."
            }
            else -> {
                "✨ **S.FOOD AI Smart Recommendation (Hai Na Good):**\n\n" +
                "Welcome! Let me curate your bespoke lunch! Since it is beautiful outside, I suggest checking out our top-trending dish:\n\n" +
                "• **Premium Hyderabadi Chicken Biryani** from *Saffron Palace* (Rated 4.8★, contains slow cooked spices).\n" +
                "• After that, indulge in the **Decadent Red Velvet Molten Cake** from *Sweet Tooth* to sign off a delicious meal!\n\n" +
                "Feel free to ask me for custom dietary recommendations or meal pairings anytime!"
            }
        }
    }
}
