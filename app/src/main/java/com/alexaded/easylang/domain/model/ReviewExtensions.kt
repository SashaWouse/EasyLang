package com.alexaded.easylang.domain.model

import com.alexaded.easylang.core.util.Grade
import com.alexaded.easylang.core.util.SrsState
import com.alexaded.easylang.core.util.scheduleNext as srsSchedule

fun VocabItem.scheduleNext(grade: Int, now: Long = System.currentTimeMillis()): VocabItem {
    val mapped = when (grade) {
        0 -> Grade.AGAIN
        1 -> Grade.HARD
        2 -> Grade.GOOD
        else -> Grade.EASY
    }
    val state = SrsState(
        easiness = easiness,
        intervalDays = intervalDays,
        repetitions = repetitions,
        nextReviewAt = nextReviewAt
    )
    val next = srsSchedule(state, mapped, now)
    return copy(
        easiness = next.easiness,
        intervalDays = next.intervalDays,
        repetitions = next.repetitions,
        nextReviewAt = next.nextReviewAt
    )
}
