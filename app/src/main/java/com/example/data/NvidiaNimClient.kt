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
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val NVIDIA_TAG = "NvidiaNimClient"
private const val NVIDIA_CHAT_ENDPOINT = "https://integrate.api.nvidia.com/v1/chat/completions"
private const val NVIDIA_MODELS_ENDPOINT = "https://integrate.api.nvidia.com/v1/models"
private const val PLACEHOLDER_KEY = "MY_NVIDIA_API_KEY"

/**
 * Self-Healing Third-Party NVIDIA NIM OpenAI-compatible client used as automatic fallback
 * behind Firebase AI Logic (Gemini) and for live provider verification.
 *
 * Resilience guarantees:
 *  - Never depends on a single hardcoded model that can hit HTTP 410 (End of Life).
 *  - Tries active 2026 NVIDIA NIM models first, and if any model returns 410/404/unavailable,
 *    automatically discovers currently live chat/instruct models from GET /v1/models,
 *    caches the working model ID, and retries seamlessly.
 *  - Automatically strips <think>...</think> blocks from reasoning models and retries without
 *    `response_format` if a specific NIM endpoint rejects strict `json_object` mode.
 */
class NvidiaNimClient {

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

    @Volatile
    private var cachedDiscoveredModels: List<String> = emptyList()

    fun currentModelName(): String = activeModel

    fun isConfigured(): Boolean {
        val key = BuildConfig.NVIDIA_API_KEY.trim()
        return key.isNotEmpty() && key != PLACEHOLDER_KEY && !key.startsWith("MY_")
    }

    suspend fun generateJson(systemInstruction: String, userPrompt: String): String =
        withContext(Dispatchers.IO) {
            val content = executeChatCompletionWithAutoHeal(
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                enforceJson = true,
                maxTokens = 3200
            )
            extractCleanJson(content)
        }

    suspend fun generateText(systemInstruction: String, userPrompt: String): String =
        withContext(Dispatchers.IO) {
            val content = executeChatCompletionWithAutoHeal(
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                enforceJson = false,
                maxTokens = 2600
            )
            stripThinkingTags(content)
        }

    suspend fun verifyHealth(): ProviderHealthStatus = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext ProviderHealthStatus(
                providerName = "NVIDIA NIM (Auto Fallback)",
                modelName = currentModelName(),
                state = "KEY_MISSING",
                latencyMs = 0L,
                detail = "Set NVIDIA_API_KEY in AI Studio Secrets panel to enable NVIDIA fallback."
            )
        }

        val start = System.currentTimeMillis()
        try {
            val reply = executeChatCompletionWithAutoHeal(
                systemInstruction = "Reply ONLY with JSON: {\"status\":\"ok\"}",
                userPrompt = "Health check ping.",
                enforceJson = true,
                maxTokens = 60
            )
            val latency = System.currentTimeMillis() - start
            val clean = extractCleanJson(reply)
            val ok = clean.contains("ok", ignoreCase = true) || reply.isNotBlank()
            ProviderHealthStatus(
                providerName = "NVIDIA NIM (Auto Fallback)",
                modelName = currentModelName(),
                state = if (ok) "VERIFIED" else "ERROR",
                latencyMs = latency,
                detail = if (ok) "Connected via ${currentModelName()} (${latency}ms)" else "Unexpected response"
            )
        } catch (e: Exception) {
            val latency = System.currentTimeMillis() - start
            runCatching { Log.e(NVIDIA_TAG, "NVIDIA health check failed: ${e.message}") }
            ProviderHealthStatus(
                providerName = "NVIDIA NIM (Auto Fallback)",
                modelName = currentModelName(),
                state = "ERROR",
                latencyMs = latency,
                detail = e.localizedMessage?.take(140) ?: "Connection failed"
            )
        }
    }

    private class HttpFailure(val code: Int, val detail: String) :
        IllegalStateException("NVIDIA NIM error ($code): $detail")

    private fun executeChatCompletionWithAutoHeal(
        systemInstruction: String,
        userPrompt: String,
        enforceJson: Boolean,
        maxTokens: Int
    ): String {
        if (!isConfigured()) {
            throw IllegalStateException("NVIDIA_API_KEY is not configured in AI Studio Secrets.")
        }

        // Build prioritized queue: currently cached active model -> defaults -> cached live catalog
        val tried = LinkedHashSet<String>()
        val initialQueue = ArrayDeque<String>().apply {
            add(activeModel)
            DEFAULT_CANDIDATE_MODELS.forEach { if (!contains(it)) add(it) }
            cachedDiscoveredModels.forEach { if (!contains(it)) add(it) }
        }

        var discoveredThisCall = false
        var lastError: Exception? = null

        while (initialQueue.isNotEmpty() && tried.size < 8) {
            val modelId = initialQueue.removeFirst()
            if (!tried.add(modelId)) continue

            try {
                val result = callSingleModelWithFormatRetry(
                    modelId = modelId,
                    systemInstruction = systemInstruction,
                    userPrompt = userPrompt,
                    enforceJson = enforceJson,
                    maxTokens = maxTokens
                )
                activeModel = modelId
                return result
            } catch (e: HttpFailure) {
                lastError = e
                // Immediately fail on auth errors (401/403) — switching models won't fix an invalid key
                if (e.code == 401 || e.code == 403) {
                    throw e
                }
                val isModelLifecycleError = e.code == 410 || e.code == 404 ||
                    (e.code == 400 && (
                        e.detail.contains("model", ignoreCase = true) ||
                            e.detail.contains("end of life", ignoreCase = true) ||
                            e.detail.contains("not found", ignoreCase = true) ||
                            e.detail.contains("deprecated", ignoreCase = true)
                        ))

                runCatching {
                    Log.w(NVIDIA_TAG, "Model '$modelId' failed (HTTP ${e.code}); auto-healing to next active NIM model...")
                }

                // Trigger live GET /v1/models discovery once on 410/404/model errors so we always find active models
                if (isModelLifecycleError && !discoveredThisCall) {
                    discoveredThisCall = true
                    val liveModels = discoverLiveChatModels()
                    if (liveModels.isNotEmpty()) {
                        cachedDiscoveredModels = liveModels
                        // Prepend newly discovered live models that haven't been tried yet
                        liveModels.asReversed().forEach { liveId ->
                            if (liveId !in tried && !initialQueue.contains(liveId)) {
                                initialQueue.addFirst(liveId)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                lastError = e
                runCatching { Log.w(NVIDIA_TAG, "Model '$modelId' exception: ${e.message}") }
            }
        }

        throw lastError ?: IllegalStateException("No active NVIDIA NIM chat model responded.")
    }

    private fun callSingleModelWithFormatRetry(
        modelId: String,
        systemInstruction: String,
        userPrompt: String,
        enforceJson: Boolean,
        maxTokens: Int
    ): String {
        return try {
            executeRawChatRequest(
                modelId = modelId,
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                includeJsonResponseFormat = enforceJson,
                maxTokens = maxTokens
            )
        } catch (e: HttpFailure) {
            // Some NIM endpoints reject `response_format: {type: json_object}` with 400/422;
            // retry cleanly on the same model without response_format (relying on strict prompt + JSON sanitizer).
            val formatRejected = enforceJson && (e.code == 400 || e.code == 422) &&
                !e.detail.contains("end of life", ignoreCase = true) &&
                !e.detail.contains("not found", ignoreCase = true) &&
                !e.detail.contains("does not exist", ignoreCase = true)
            if (formatRejected) {
                executeRawChatRequest(
                    modelId = modelId,
                    systemInstruction = systemInstruction,
                    userPrompt = userPrompt,
                    includeJsonResponseFormat = false,
                    maxTokens = maxTokens
                )
            } else {
                throw e
            }
        }
    }

    private fun executeRawChatRequest(
        modelId: String,
        systemInstruction: String,
        userPrompt: String,
        includeJsonResponseFormat: Boolean,
        maxTokens: Int
    ): String {
        val payload = JSONObject().apply {
            put("model", modelId)
            put(
                "messages",
                JSONArray().apply {
                    put(
                        JSONObject().apply {
                            put("role", "system")
                            put("content", systemInstruction)
                        }
                    )
                    put(
                        JSONObject().apply {
                            put("role", "user")
                            put("content", userPrompt)
                        }
                    )
                }
            )
            put("temperature", if (includeJsonResponseFormat) 0.25 else 0.45)
            put("max_tokens", maxTokens)
            if (includeJsonResponseFormat) {
                put("response_format", JSONObject().put("type", "json_object"))
            }
        }

        val request = Request.Builder()
            .url(NVIDIA_CHAT_ENDPOINT)
            .addHeader("Accept", "application/json")
            .addHeader("Content-Type", "application/json")
            .addHeader("Authorization", "Bearer ${BuildConfig.NVIDIA_API_KEY.trim()}")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        client.newCall(request).execute().use { response ->
            val bodyStr = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val safeMsg = try {
                    val json = JSONObject(bodyStr)
                    json.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
                        ?: json.optString("detail").takeIf { it.isNotBlank() }
                        ?: json.optString("title").takeIf { it.isNotBlank() }
                        ?: "HTTP ${response.code}"
                } catch (_: Exception) {
                    "HTTP ${response.code}"
                }
                throw HttpFailure(response.code, safeMsg)
            }

            val root = JSONObject(bodyStr)
            val choices = root.optJSONArray("choices")
                ?: throw IllegalStateException("NVIDIA NIM returned no choices.")
            if (choices.length() == 0) {
                throw IllegalStateException("NVIDIA NIM choices array was empty.")
            }
            val message = choices.getJSONObject(0).optJSONObject("message")
                ?: throw IllegalStateException("NVIDIA NIM choice missing message.")
            val content = message.optString("content", "").trim()
            if (content.isBlank()) {
                throw IllegalStateException("NVIDIA NIM returned blank content.")
            }
            return content
        }
    }

    private fun discoverLiveChatModels(): List<String> {
        return try {
            val request = Request.Builder()
                .url(NVIDIA_MODELS_ENDPOINT)
                .addHeader("Accept", "application/json")
                .addHeader("Authorization", "Bearer ${BuildConfig.NVIDIA_API_KEY.trim()}")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val body = response.body?.string().orEmpty()
                val arr = JSONObject(body).optJSONArray("data") ?: return emptyList()
                val rawIds = (0 until arr.length()).mapNotNull { i ->
                    arr.optJSONObject(i)?.optString("id")?.trim()?.takeIf { it.isNotBlank() }
                }
                rankDiscoveredChatModels(rawIds)
            }
        } catch (e: Exception) {
            runCatching { Log.w(NVIDIA_TAG, "Live NIM model discovery skipped: ${e.message}") }
            emptyList()
        }
    }

    companion object {
        /**
         * Prioritized active 2026 NVIDIA NIM chat/instruct models (replaces EOL llama-3.3-70b-instruct).
         * If any entry retires in the future, live GET /v1/models discovery automatically self-heals.
         */
        val DEFAULT_CANDIDATE_MODELS: List<String> = listOf(
            "nvidia/nemotron-3.5-super-vl-120b-a12b",
            "nvidia/nemotron-3.5-lightning-30b-a3b",
            "nvidia/nemotron-3.5-bolt-e4b",
            "nvidia/nemotron-3-ultra-550b-a55b",
            "meta/llama-3.1-70b-instruct",
            "meta/llama-3.1-8b-instruct"
        )

        private val NON_CHAT_MODEL_TOKENS = listOf(
            "embed", "rerank", "parse", "guard", "safety", "shield", "reward",
            "retriever", "vision-only", "clip", "sdxl", "flux", "diffusion",
            "whisper", "asr", "tts", "audio", "speech", "canary", "parakeet",
            "cosmos", "video", "ocr", "deplot", "kosmos", "paligemma", "vila",
            "neva", "fuyu", "grounding", "bge", "e5-", "nv-embed", "snowflake",
            "llama-3.3-70b-instruct" // explicitly exclude known EOL model
        )

        fun rankDiscoveredChatModels(rawIds: List<String>): List<String> {
            return rawIds
                .distinct()
                .filter { id ->
                    val lower = id.lowercase(Locale.US)
                    NON_CHAT_MODEL_TOKENS.none { lower.contains(it) }
                }
                .map { id ->
                    val lower = id.lowercase(Locale.US)
                    var score = 0
                    if (lower.startsWith("nvidia/nemotron")) score += 45
                    if (lower.contains("nemotron-3.5") || lower.contains("nemotron-3")) score += 20
                    if (lower.startsWith("meta/llama-4")) score += 50
                    if (lower.startsWith("qwen/")) score += 38
                    if (lower.startsWith("mistralai/")) score += 34
                    if (lower.startsWith("deepseek-ai/")) score += 32
                    if (lower.startsWith("google/gemma")) score += 28
                    if (lower.startsWith("meta/llama-3.1")) score += 25
                    if (lower.contains("instruct") || lower.contains("chat") || lower.contains("super") || lower.contains("lightning") || lower.contains("bolt")) {
                        score += 18
                    }
                    if (lower.contains("mini") || lower.contains("1b") || lower.contains("3b")) score -= 8
                    id to score
                }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
                .map { it.first }
                .take(8)
        }

        fun stripThinkingTags(raw: String): String {
            return raw
                .replace(Regex("(?s)<think>.*?</think>"), "")
                .trim()
        }

        fun extractCleanJson(raw: String): String {
            val cleaned = stripThinkingTags(raw)
                .removePrefix("```json")
                .removePrefix("```JSON")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            if (cleaned.startsWith("{") && cleaned.endsWith("}")) return cleaned
            val firstBrace = cleaned.indexOf('{')
            val lastBrace = cleaned.lastIndexOf('}')
            if (firstBrace >= 0 && lastBrace > firstBrace) {
                return cleaned.substring(firstBrace, lastBrace + 1)
            }
            return cleaned
        }
    }
}
