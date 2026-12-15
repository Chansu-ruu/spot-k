package com.barabara.core.application

import com.barabara.core.model.SignId
import com.barabara.core.model.CardProgress
import java.time.Instant

data class StudyHistoryEntry(val signId: SignId, val progress: CardProgress, val lastReviewedAt: Instant)

class LoadStudyHistoryUseCase(private val repository: LearningRepository) {
    fun execute(): List<StudyHistoryEntry> = repository.inTransaction {
        allProgress().mapNotNull { (id, progress) ->
            progress.lastReviewedAt?.let { StudyHistoryEntry(id, progress, it) }
        }.sortedByDescending { it.lastReviewedAt }
    }
}
