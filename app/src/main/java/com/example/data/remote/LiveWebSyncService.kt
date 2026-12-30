package com.example.data.remote

import android.util.Log
import com.example.data.model.AdmissionCategory
import com.example.data.model.AdmissionNotice
import com.example.data.model.NoticeStatus
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "LiveWebSyncService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class LiveWebSyncService {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val noticeSchema = Schema.obj(
        properties = mapOf(
            "notices" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "universityId" to Schema.string(description = "Lowercase slug e.g. du, ru, buet, gst"),
                        "universityName" to Schema.string(),
                        "universityShort" to Schema.string(),
                        "title" to Schema.string(),
                        "unit" to Schema.string(),
                        "category" to Schema.enumeration(
                            listOf("GENERAL", "ENGINEERING", "MEDICAL", "GST", "AGRICULTURE", "SCIENCE_TECH", "PRIVATE")
                        ),
                        "applicationStart" to Schema.string(description = "YYYY-MM-DD or empty if unknown"),
                        "applicationDeadline" to Schema.string(description = "YYYY-MM-DD"),
                        "examDate" to Schema.string(description = "YYYY-MM-DD or TBA"),
                        "applicationFee" to Schema.string(),
                        "eligibility" to Schema.string(),
                        "officialUrl" to Schema.string(),
                        "summary" to Schema.string(description = "Concise factual 1-sentence summary, no extra fluff"),
                        "status" to Schema.enumeration(
                            listOf("UPCOMING", "OPEN", "CLOSING_SOON", "CLOSED", "EXAM_SOON")
                        )
                    )
                ),
                description = "Extracted admission notices strictly from the supplied HTML text"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = noticeSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private suspend fun fetchCleanText(url: String): String = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Android; AdmissionTrackerPro/1.0)")
            .build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code} fetching $url")
            }
            val html = resp.body?.string().orEmpty()
            html.replace(Regex("(?is)<script.*?>.*?</script>"), " ")
                .replace(Regex("(?is)<style.*?>.*?</style>"), " ")
                .replace(Regex("<[^>]+>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .take(18_000)
        }
    }

    suspend fun syncFromAdmissionWebsites(): Result<List<AdmissionNotice>> {
        val sources = listOf(
            "https://admission-calendar.com/",
            "https://admission.ru.ac.bd/",
            "https://admission.eis.du.ac.bd/"
        )
        return try {
            val fetchedSnippets = mutableListOf<Pair<String, String>>()
            for (url in sources) {
                try {
                    val text = fetchCleanText(url)
                    if (text.length > 80) {
                        fetchedSnippets += url to text.take(8_000)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Could not fetch $url: ${e.message}")
                }
            }

            if (fetchedSnippets.isEmpty()) {
                return Result.failure(
                    IllegalStateException("Unable to reach admission-calendar.com or university portals. Check internet connection.")
                )
            }

            val combinedInput = fetchedSnippets.joinToString("\n\n") { (url, body) ->
                "SOURCE: $url\nCONTENT: $body"
            }

            val prompt = """
                Extract ONLY real, verifiable university admission notices and dates present in the supplied website content below.
                Rules:
                - Do NOT invent dates, fees, or extra commentary.
                - Keep summary strictly 1 concise factual sentence.
                - Use YYYY-MM-DD format for applicationDeadline and examDate whenever a clear calendar date exists.
                - If no concrete deadline is present for an entry, skip that entry.
                
                $combinedInput
            """.trimIndent()

            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Empty response from AI parser."))
            }

            val root = JSONObject(jsonString)
            val arr = root.optJSONArray("notices") ?: return Result.success(emptyList())
            val parsed = mutableListOf<AdmissionNotice>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val uniShort = obj.optString("universityShort").trim()
                val title = obj.optString("title").trim()
                val deadline = obj.optString("applicationDeadline").trim()
                if (uniShort.isBlank() || title.isBlank() || deadline.isBlank()) continue

                val slug = "${uniShort.lowercase().replace(Regex("[^a-z0-9]"), "_")}_${deadline.replace(Regex("[^0-9]"), "")}"
                parsed += AdmissionNotice(
                    id = slug.take(64),
                    universityId = obj.optString("universityId").ifBlank { uniShort.lowercase() }.take(64),
                    universityName = obj.optString("universityName").ifBlank { uniShort }.take(120),
                    universityShort = uniShort.take(24),
                    title = title.take(200),
                    unit = obj.optString("unit").ifBlank { "All Units" }.take(80),
                    category = AdmissionCategory.safeValueOf(obj.optString("category")).name,
                    applicationStart = obj.optString("applicationStart").take(40),
                    applicationDeadline = deadline.take(40),
                    examDate = obj.optString("examDate").ifBlank { "TBA" }.take(60),
                    applicationFee = obj.optString("applicationFee").take(40),
                    eligibility = obj.optString("eligibility").take(500),
                    officialUrl = obj.optString("officialUrl").take(300),
                    sourceUrl = "https://admission-calendar.com/",
                    summary = obj.optString("summary").take(800),
                    status = NoticeStatus.safeValueOf(obj.optString("status")).name
                )
            }
            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Live web sync timed out", e)
            Result.failure(IllegalStateException("Live sync timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Live web sync failed", e)
            Result.failure(e)
        }
    }
}
