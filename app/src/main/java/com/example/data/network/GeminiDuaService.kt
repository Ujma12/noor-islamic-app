package com.example.data.network

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiGenConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiGenConfig(
    @Json(name = "temperature") val temperature: Float? = 0.7f,
    @Json(name = "topP") val topP: Float? = 0.95f,
    @Json(name = "topK") val topK: Int? = 40
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null
)

interface GeminiRestApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .build()

    val service: GeminiRestApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiRestApi::class.java)
    }

    suspend fun askDuaAndReflection(userPrompt: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext Result.failure(
                    IllegalStateException("Gemini API key is not configured. Please set your key in the AI Studio Secrets panel.")
                )
            }

            val systemInstruction = GeminiContent(
                parts = listOf(
                    GeminiPart(
                        text = "You are 'Noor Spiritual Companion', an authentic, mindful, and compassionate Islamic spiritual guide. " +
                                "Your goal is to summarize authentic Quranic verses, authentic Hadith supplications (from Bukhari, Muslim, Tirmidhi, Hisn al-Muslim), " +
                                "and relevant Names of Allah for the user's emotional state or life situation in serene, poetic, yet accessible and plain language. " +
                                "Structure your answer cleanly into 3 sections: " +
                                "1. Divine Name to Anchor In (with brief contemplative meaning), " +
                                "2. Authentic Prophetic Dua (Arabic + Transliteration + Clear English + Authentic Source), " +
                                "3. Mindful Spiritual Step (1 gentle practical action or reflection for the day). " +
                                "Keep tone soothing, hopeful, spiritually uplifting, free of sectarian dispute."
                    )
                )
            )

            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(
                                text = "The user describes their current mood or situation: \"$userPrompt\". " +
                                        "Please provide a personalized, soothing spiritual reflection with the most relevant Divine Name, authentic dua with source, and mindful step."
                            )
                        )
                    )
                ),
                systemInstruction = systemInstruction,
                generationConfig = GeminiGenConfig(temperature = 0.7f)
            )

            val response = service.generateContent(apiKey, request)
            val output = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!output.isNullOrBlank()) {
                Result.success(output)
            } else {
                Result.failure(Exception("Received empty response from spiritual assistant."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
