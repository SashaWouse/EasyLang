package com.alexaded.easylang.core.util

import com.alexaded.easylang.domain.model.VocabItem
import kotlin.math.max
import kotlin.math.roundToInt

fun scheduleNext(item: VocabItem, grade: Int): VocabItem {
    var e = item.easiness
    e = max(1.3, e + (0.1 - (3 - grade) * (0.08 + (3 - grade) * 0.02)))
    val reps = if (grade < 2) 0 else item.repetitions + 1
    val interval = when {
        reps <= 1 -> 1
        reps == 2 -> 3
        else -> (item.intervalDays * e).roundToInt().coerceAtLeast(1)
    }
    val next = System.currentTimeMillis() + interval * 86_400_000L
    return item.copy(easiness = e, repetitions = reps, intervalDays = interval, nextReviewAt = next)
}
