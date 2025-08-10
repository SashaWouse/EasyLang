package com.alexaded.easylang.core.util

import com.alexaded.easylang.domain.model.VocabItem
import kotlin.math.max
import kotlin.math.roundToInt

/** User feedback after a review. */
enum class Grade { AGAIN, HARD, GOOD, EASY }

/** Minimal SRS state you can store alongside your vocab item. */
data class SrsState(
    val easiness: Double = 2.5,         // SM-2 E-Factor
    val intervalDays: Int = 1,          // next interval in days
    val repetitions: Int = 0,           // consecutive successes
    val nextReviewAt: Long = System.currentTimeMillis()
)

/** Map Int -> Grade safely (0..3). */
fun gradeFromInt(i: Int): Grade = when (i) {
    0 -> Grade.AGAIN
    1 -> Grade.HARD
    2 -> Grade.GOOD
    else -> Grade.EASY
}

/** Core SM-2-ish scheduler that works on SrsState. */
fun scheduleNext(
    state: SrsState,
    grade: Grade,
    now: Long = System.currentTimeMillis()
): SrsState {
    val q = when (grade) {              // map to SM-2 "quality" 0..5
        Grade.AGAIN -> 0
        Grade.HARD  -> 3
        Grade.GOOD  -> 4
        Grade.EASY  -> 5
    }

    // Update easiness (SM-2 formula), clamp to 1.3+
    val newE = max(1.3, state.easiness + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))

    val (newReps, newInterval) = when (grade) {
        Grade.AGAIN -> 0 to 1
        else -> {
            val reps = state.repetitions + 1
            val interval = when (reps) {
                1 -> 1
                2 -> 6
                else -> (state.intervalDays * newE).roundToInt().coerceAtLeast(1)
            }
            reps to interval
        }
    }

    val nextTime = now + newInterval * 24L * 60L * 60L * 1000L

    return SrsState(
        easiness = newE,
        intervalDays = newInterval,
        repetitions = newReps,
        nextReviewAt = nextTime
    )
}

/* ---------- Helpers to use VocabItem directly ---------- */

private fun VocabItem.toSrsState() = SrsState(
    easiness = easiness,
    intervalDays = intervalDays,
    repetitions = repetitions,
    nextReviewAt = nextReviewAt
)

private fun VocabItem.with(state: SrsState) = copy(
    easiness = state.easiness,
    intervalDays = state.intervalDays,
    repetitions = state.repetitions,
    nextReviewAt = state.nextReviewAt
)

/** Overload: schedule directly on VocabItem + Grade. */
fun scheduleNext(item: VocabItem, grade: Grade): VocabItem =
    item.with(scheduleNext(item.toSrsState(), grade))

/** Overload: schedule directly on VocabItem + Int (0=Again,1=Hard,2=Good,3=Easy). */
fun scheduleNext(item: VocabItem, gradeInt: Int): VocabItem =
    scheduleNext(item, gradeFromInt(gradeInt))
