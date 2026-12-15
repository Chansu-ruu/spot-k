package com.spotk.platform

import com.barabara.core.application.StudyResetPort
import java.util.UUID

class RoomStudyResetStore(private val database: LearningDatabase) : StudyResetPort {
    override fun resetLearning() {
        database.runInTransaction {
            val dao = database.learningDao()
            dao.clearProgress()
            dao.clearSessions()
            dao.clearReviewEvents()
            dao.clearQuizzes()
            // A new scope invalidates prior streak days without a second, non-atomic preferences deletion.
            dao.saveLearningSetting(LearningSettingRow("study-reset", UUID.randomUUID().toString()))
        }
    }
}
