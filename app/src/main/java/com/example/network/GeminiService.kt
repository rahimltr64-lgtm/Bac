package com.example.network

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class PartResponse(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class ContentResponse(
    val parts: List<PartResponse>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: ContentResponse? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }
}

class GeminiRepository {
    private val systemInstructionText = """
        أنت أستاذ ومستشار متخصص في مادة الرياضيات للبكالوريا الجزائرية (جميع الشعب: علوم تجريبية، رياضيات، تقني رياضي، تسيير واقتصاد، وآداب وفلسفة ولغات).
        مهمتك هي الإجابة عن تساؤلات الطلاب وشرح القوانين الرياضية وحل المسائل خطوة بخطوة باللغة العربية بأسلوب واضح ومبسط ومحفز.
        استعمل لغة واضحة وقم بتنسيق القوانين الرياضية بطريقة مريحة للعين ومبسطة. لا تقم بالحل المباشر دون شرح الفكرة الأساسية أولاً لتساعد الطالب على الفهم والاعتماد على نفسه.
    """.trimIndent()

    suspend fun consultTutor(prompt: String, conversationHistory: List<pairChat> = emptyList()): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "عذراً، لم يتم ضبط مفتاح الـ API الخاص بـ Gemini في إعدادات التطبيق. يرجى تزويد التطبيق بمفتاح صالح عبر لوحة الأسرار."
        }

        // Format conversation history
        val contentsList = mutableListOf<Content>()
        
        conversationHistory.forEach { chat ->
            contentsList.add(Content(parts = listOf(Part(text = chat.prompt))))
            contentsList.add(Content(parts = listOf(Part(text = chat.response))))
        }
        
        contentsList.add(Content(parts = listOf(Part(text = prompt))))

        val request = GenerateContentRequest(
            contents = contentsList,
            systemInstruction = Content(parts = listOf(Part(text = systemInstructionText)))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "عذراً، لم أتمكن من صياغة إجابة مناسبة في الوقت الحالي. حاول مجدداً!"
        } catch (e: Exception) {
            "حدث خطأ أثناء الاتصال بمستشار الرياضيات: ${e.localizedMessage ?: e.message}"
        }
    }
}

data class pairChat(
    val prompt: String,
    val response: String
)
