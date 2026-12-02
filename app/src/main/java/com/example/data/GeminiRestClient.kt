package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val GEMINI_REST_TAG = "GeminiRestClient"
private const val GEMINI_REST_BASE = "https://generativelanguage.googleapis.com/v1beta/models"
private const val PLACEHOLDER_GEMINI_KEY = "MY_GEMINI_API_KEY"

/**
 * Optional direct Gemini REST fallback used only when `BuildConfig.GEMINI_API_KEY` is configured
 * in local `.env` or GitHub Actions Secrets. Covers cases where Firebase App Check rejects an
 * unregistered debug keystore SHA-1 while keeping zero keys in the public repository.
 */
class GeminiRestClient {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(55, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    @Volatile
    private var activeModel: String = DEFAULT_CANDIDATE_MODELS.first()

    fun currentModelName(): String = activeModel

    fun isConfigured(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY.trim()
        return key.isNotEmpty() && key != PLACEHOLDER_GEMINI_KEY && !key.startsWith("MY_")
    }

    suspend fun generateJson(systemInstruction: String, userPrompt: String): String =
        withContext(Dispatchers.IO) {
            val content = executeGenerateContent(
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                enforceJson = true,
                maxTokens = 3200
            )
            NvidiaNimClient.extractCleanJson(content)
        }

    suspend fun generateText(systemInstruction: String, userPrompt: String): String =
        withContext(Dispatchers.IO) {
            executeGenerateContent(
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                enforceJson = false,
                maxTokens = 2600
            ).trim()
        }

    suspend fun verifyHealth(): ProviderHealthStatus = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext ProviderHealthStatus(
                providerName = "Gemini (REST Fallback)",
                modelName = currentModelName(),
                state = "KEY_MISSING",
                latencyMs = 0L,
                detail = "Optional GEMINI_API_KEY not configured."
            )
        }

        val start = System.currentTimeMillis()
        try {
            val reply = executeGenerateContent(
                systemInstruction = "Reply ONLY with VERIFIED.",
                userPrompt = "Health check ping.",
                enforceJson = false,
                maxTokens = 20
            )
            val latency = System.currentTimeMillis() - start
            val ok = reply.isNotBlank()
            ProviderHealthStatus(
                providerName = "Gemini (REST Fallback)",
                modelName = "${currentModelName()} • Gemini REST",
                state = if (ok) "VERIFIED" else "ERROR",
                latencyMs = latency,
                detail = if (ok) "Gemini REST API active (${latency}ms)" else "Empty response"
            )
        } catch (e: Exception) {
            val latency = System.currentTimeMillis() - start
            runCatching { Log.w(GEMINI_REST_TAG, "Gemini REST health check failed: ${e.message}") }
            ProviderHealthStatus(
                providerName = "Gemini (REST Fallback)",
                modelName = "${currentModelName()} • Gemini REST",
                state = "ERROR",
                latencyMs = latency,
                detail = e.localizedMessage?.take(120) ?: "Gemini REST failed"
            )
        }
    }

    private fun executeGenerateContent(
        systemInstruction: String,
        userPrompt: String,
        enforceJson: Boolean,
        maxTokens: Int
    ): String {
        if (!isConfigured()) {
            throw IllegalStateException("GEMINI_API_KEY is not configured.")
        }
        val key = BuildConfig.GEMINI_API_KEY.trim()
        val queue = LinkedHashSet<String>().apply {
            add(activeModel)
            addAll(DEFAULT_CANDIDATE_MODELS)
        }
        var lastError: Exception? = null
        for (modelId in queue) {
            try {
                val text = callModel(
                    apiKey = key,
                    modelId = modelId,
                    systemInstruction = systemInstruction,
                    userPrompt = userPrompt,
                    enforceJson = enforceJson,
                    maxTokens = maxTokens
                )
                if (text.isNotBlank()) {
                    activeModel = modelId
                    return text
                }
            } catch (e: Exception) {
                lastError = e
                runCatching { Log.w(GEMINI_REST_TAG, "Gemini REST model $modelId failed: ${e.message}") }
            }
        }
        throw lastError ?: IllegalStateException("All Gemini REST fallback models failed.")
    }

    private fun callModel(
        apiKey: String,
        modelId: String,
        systemInstruction: String,
        userPrompt: String,
        enforceJson: Boolean,
        maxTokens: Int
    ): String {
        val bodyJson = JSONObject().apply {
            if (systemInstruction.isNotBlank()) {
                put(
                    "systemInstruction",
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
                )
            }
            put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.35)
                    put("maxOutputTokens", maxTokens)
                    if (enforceJson) {
                        put("responseMimeType", "application/json")
                    }
                }
            )
        }

        val request = Request.Builder()
            .url("$GEMINI_REST_BASE/$modelId:generateContent")
            .post(bodyJson.toString().toRequestBody(jsonMediaType))
            .addHeader("x-goog-api-key", keyOrEmpty(apiKey))
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val msg = runCatching {
                    JSONObject(raw).optJSONObject("error")?.optString("message")
                }.getOrNull()?.takeIf { it.isNotBlank() } ?: "HTTP ${resp.code}"
                throw IllegalStateException("Gemini REST ($modelId): $msg")
            }
            return extractCandidateText(raw)
        }
    }

    private fun keyOrEmpty(key: String): String = key.trim()

    companion object {
        val DEFAULT_CANDIDATE_MODELS: List<String> = listOf(
            "gemini-2.5-flash",
            "gemini-2.0-flash",
            "gemini-2.5-flash-lite"
        )

        fun extractCandidateText(rawResponseJson: String): String {
            val root = JSONObject(rawResponseJson)
            val candidates = root.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val content = candidates.optJSONObject(0)?.optJSONObject("content") ?: return ""
            val parts = content.optJSONArray("parts") ?: return ""
            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                val text = parts.optJSONObject(i)?.optString("text", "").orEmpty()
                if (text.isNotBlank()) {
                    if (sb.isNotEmpty()) sb.append('\n')
                    sb.append(text)
                }
            }
            return sb.toString().trim()
        }
    }
}
