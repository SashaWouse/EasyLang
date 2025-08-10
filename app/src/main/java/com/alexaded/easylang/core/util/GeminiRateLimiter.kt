// core/util/GeminiRateLimiter.kt
package com.alexaded.easylang.core.util

import android.content.Context
import androidx.core.content.edit
import kotlin.math.max

object GeminiRateLimiter {
    private const val PREFS = "gemini_rate_limiter"
    private const val KEY_LAST_MINUTE = "last_minute"
    private const val KEY_COUNT_MINUTE = "count_minute"
    private const val KEY_LAST_MONTH = "last_month"
    private const val KEY_COUNT_MONTH = "count_month"

    private const val LIMIT_PER_MIN = 60
    private const val LIMIT_PER_MONTH = 1500
    private const val MIN_MS = 60_000L
    private const val MONTH_MS = 30L * 24 * 60 * 60 * 1000

    fun canMakeRequest(context: Context): Boolean {
        val (minCount, minResetIn) = minuteUsage(context)
        if (minCount >= LIMIT_PER_MIN && minResetIn > 0) return false
        val (monthCount, monthResetIn) = monthUsage(context)
        if (monthCount >= LIMIT_PER_MONTH && monthResetIn > 0) return false
        return true
    }

    fun recordRequest(context: Context) {
        val now = System.currentTimeMillis()
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit {
            // per-minute
            val lastMin = prefs.getLong(KEY_LAST_MINUTE, 0L)
            var cMin = prefs.getInt(KEY_COUNT_MINUTE, 0)
            if (now - lastMin >= MIN_MS) cMin = 0
            putLong(KEY_LAST_MINUTE, now)
            putInt(KEY_COUNT_MINUTE, cMin + 1)

            // per-month
            val lastMonth = prefs.getLong(KEY_LAST_MONTH, 0L)
            var cMonth = prefs.getInt(KEY_COUNT_MONTH, 0)
            if (now - lastMonth >= MONTH_MS) cMonth = 0
            putLong(KEY_LAST_MONTH, now)
            putInt(KEY_COUNT_MONTH, cMonth + 1)
        }
    }

    /** Returns (countThisMinute, millisUntilResetInThisMinute) */
    fun minuteUsage(context: Context): Pair<Int, Long> {
        val now = System.currentTimeMillis()
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val last = p.getLong(KEY_LAST_MINUTE, 0L)
        val count = if (now - last >= MIN_MS) 0 else p.getInt(KEY_COUNT_MINUTE, 0)
        val resetIn = if (count == 0) 0L else max(0L, MIN_MS - (now - last))
        return count to resetIn
    }

    /** Returns (countThisMonth, millisUntilResetInThisMonth) */
    fun monthUsage(context: Context): Pair<Int, Long> {
        val now = System.currentTimeMillis()
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val last = p.getLong(KEY_LAST_MONTH, 0L)
        val count = if (now - last >= MONTH_MS) 0 else p.getInt(KEY_COUNT_MONTH, 0)
        val resetIn = if (count == 0) 0L else max(0L, MONTH_MS - (now - last))
        return count to resetIn
    }

    fun minuteRemaining(context: Context) = (LIMIT_PER_MIN - minuteUsage(context).first).coerceAtLeast(0)
    fun monthRemaining(context: Context) = (LIMIT_PER_MONTH - monthUsage(context).first).coerceAtLeast(0)
}
