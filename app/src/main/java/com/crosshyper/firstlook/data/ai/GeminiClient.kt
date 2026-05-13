package com.crosshyper.firstlook.data.ai

import com.crosshyper.firstlook.BuildConfig
import com.crosshyper.firstlook.domain.model.AnalysisMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class GeminiClient(
    private val httpClient: OkHttpClient = defaultOkHttp(),
    private val json: Json = defaultJson()
) {

    suspend fun analyzeImageBase64Jpeg(base64: String, mode: AnalysisMode): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        require(apiKey.isNotBlank()) {
            "GEMINI_API_KEY boş. local.properties içine GEMINI_API_KEY=... ekleyip tekrar derleyin."
        }

        val model = "gemini-3.1-flash-lite-preview"
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"

        val bodyObj = GeminiGenerateContentRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart(text = GeminiPrompts.buildPrompt(mode)),
                        GeminiPart(
                            inlineData = GeminiInlineData(
                                mimeType = "image/jpeg",
                                data = base64
                            )
                        )
                    )
                )
            ),
            generationConfig = GeminiGenerationConfig(maxOutputTokens = 1500)
        )

        val bodyJson = json.encodeToString(GeminiGenerateContentRequest.serializer(), bodyObj)
        val req = Request.Builder()
            .url(url)
            .post(bodyJson.toRequestBody("application/json".toMediaType()))
            .build()

        httpClient.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("Gemini isteği başarısız (HTTP ${resp.code}). $raw")
            }

            val parsed = runCatching {
                json.decodeFromString(GeminiGenerateContentResponse.serializer(), raw)
            }.getOrNull()

            parsed?.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull { it.text?.isNotBlank() == true }
                ?.text
                ?: "Yanıt alınamadı."
        }
    }

    private companion object {
        fun defaultOkHttp(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
        }

        fun defaultJson(): Json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }
    }
}

@Serializable
private data class GeminiGenerateContentRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null
)

@Serializable
private data class GeminiContent(
    val parts: List<GeminiPart>
)

@Serializable
private data class GeminiPart(
    val text: String? = null,
    @SerialName("inline_data") val inlineData: GeminiInlineData? = null
)

@Serializable
private data class GeminiInlineData(
    @SerialName("mime_type") val mimeType: String,
    val data: String
)

@Serializable
private data class GeminiGenerationConfig(
    val maxOutputTokens: Int? = null
)

@Serializable
private data class GeminiGenerateContentResponse(
    val candidates: List<GeminiCandidate>? = null
)

@Serializable
private data class GeminiCandidate(
    val content: GeminiContentResponse? = null
)

@Serializable
private data class GeminiContentResponse(
    val parts: List<GeminiPartResponse> = emptyList()
)

@Serializable
private data class GeminiPartResponse(
    val text: String? = null
)

