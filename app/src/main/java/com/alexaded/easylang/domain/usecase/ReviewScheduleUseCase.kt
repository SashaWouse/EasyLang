// ReviewScheduleUseCase.kt
package com.alexaded.easylang.domain.usecase
import com.alexaded.easylang.core.util.scheduleNext
import com.alexaded.easylang.domain.model.VocabItem

class ReviewScheduleUseCase {
    operator fun invoke(item: VocabItem, grade: Int) = scheduleNext(item, grade)
}
