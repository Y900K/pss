package com.example.data

import android.content.Context
import android.util.Log
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CrashReportRecord(
    val timestampMillis: Long,
    val threadName: String,
    val exceptionClass: String,
    val summaryMessage: String,
    val stackTracePreview: String
)

/**
 * Global Crash Recovery Shield.
 *
 * Wraps the system's default UncaughtExceptionHandler so any unexpected crash is captured
 * into a local sanitized diagnostic log (zero PII, zero tokens) before handing off cleanly
 * to the Android runtime. On next launch, the owner can view, copy, or clear the report
 * directly from the App Health & Owner Console.
 */
object CrashShieldHandler {
    private const val TAG = "CrashShield"
    private const val PREFS_NAME = "psu_pulse_crash_shield"
    private const val KEY_TIMESTAMP = "last_crash_ts"
    private const val KEY_THREAD = "last_crash_thread"
    private const val KEY_EXCEPTION = "last_crash_exception"
    private const val KEY_MESSAGE = "last_crash_message"
    private const val KEY_STACK = "last_crash_stack"

    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        synchronized(this) {
            if (installed) return
            val appCtx = context.applicationContext
            val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                runCatching {
                    recordCrash(appCtx, thread.name, throwable)
                }
                previousHandler?.uncaughtException(thread, throwable)
            }
            installed = true
        }
    }

    fun recordCrash(context: Context, threadName: String, throwable: Throwable) {
        val sw = StringWriter()
        throwable.printStackTrace(PrintWriter(sw))
        val sanitizedStack = sanitizeText(sw.toString()).lines().take(18).joinToString("\n").take(1_600)
        val sanitizedMsg = sanitizeText(throwable.localizedMessage ?: "Unexpected runtime error").take(220)
        val exceptionName = throwable.javaClass.simpleName.ifBlank { "Throwable" }

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putLong(KEY_TIMESTAMP, System.currentTimeMillis())
            .putString(KEY_THREAD, threadName.take(64))
            .putString(KEY_EXCEPTION, exceptionName.take(80))
            .putString(KEY_MESSAGE, sanitizedMsg)
            .putString(KEY_STACK, sanitizedStack)
            .commit() // commit synchronously before process terminates

        runCatching {
            Log.e(TAG, "Captured crash [$exceptionName] on thread [$threadName]: $sanitizedMsg")
        }
    }

    fun getLastCrashReport(context: Context): CrashReportRecord? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ts = prefs.getLong(KEY_TIMESTAMP, 0L)
        if (ts <= 0L) return null
        return CrashReportRecord(
            timestampMillis = ts,
            threadName = prefs.getString(KEY_THREAD, "main").orEmpty(),
            exceptionClass = prefs.getString(KEY_EXCEPTION, "Exception").orEmpty(),
            summaryMessage = prefs.getString(KEY_MESSAGE, "").orEmpty(),
            stackTracePreview = prefs.getString(KEY_STACK, "").orEmpty()
        )
    }

    fun clearCrashReport(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    fun formatShareableReport(record: CrashReportRecord, appVersion: String): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val timeStr = fmt.format(Date(record.timestampMillis))
        return buildString {
            appendLine("PSU Pulse Crash Shield Report")
            appendLine("App Version: $appVersion")
            appendLine("Time: $timeStr")
            appendLine("Thread: ${record.threadName}")
            appendLine("Type: ${record.exceptionClass}")
            appendLine("Summary: ${record.summaryMessage}")
            appendLine("--- Stack Preview ---")
            append(record.stackTracePreview)
        }
    }

    private fun sanitizeText(raw: String): String {
        // Strip bearer tokens, API key patterns, or email-like strings before saving
        return raw
            .replace(Regex("AIza[0-9A-Za-z\\-_]{20,}"), "[REDACTED_KEY]")
            .replace(Regex("nvapi-[0-9A-Za-z\\-_]{16,}"), "[REDACTED_KEY]")
            .replace(Regex("Bearer\\s+[0-9A-Za-z._\\-]+"), "Bearer [REDACTED]")
            .replace(Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"), "[REDACTED_EMAIL]")
    }
}
