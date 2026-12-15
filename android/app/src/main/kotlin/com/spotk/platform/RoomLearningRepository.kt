package com.spotk.platform

import com.barabara.core.application.LearningRepository
import com.barabara.core.application.LearningTransaction
import com.barabara.core.model.CardProgress
import com.barabara.core.model.EventId
import com.barabara.core.model.Exposure
import com.barabara.core.model.ExposureId
import com.barabara.core.model.LearningSession
import com.barabara.core.model.LearningState
import com.barabara.core.model.ReviewChoice
import com.barabara.core.model.ReviewEvent
import com.barabara.core.model.SessionId
import com.barabara.core.model.SessionStatus
import com.barabara.core.model.SignCategory
import com.barabara.core.model.SignId
import java.time.Instant
import java.util.concurrent.Callable
import org.json.JSONArray
import org.json.JSONObject

/** Storage adapter; all operations in a use case share one SQLite transaction. */
class RoomLearningRepository(private val db: LearningDatabase) : LearningRepository {
    override fun <T> inTransaction(block: LearningTransaction.() -> T): T =
        db.runInTransaction(Callable { Transaction(db.learningDao()).block() })

    private class Transaction(private val dao: LearningDao) : LearningTransaction {
        override fun progressFor(signId: SignId): CardProgress = dao.progress(signId.value)?.toModel() ?: CardProgress()

        override fun saveProgress(signId: SignId, progress: CardProgress) {
            dao.saveProgress(ProgressRow(signId.value, progress.state.name, progress.knowStreak,
                progress.dueAt?.toString(), progress.lastReviewedAt?.toString()))
        }

        override fun activeSession(): LearningSession? = dao.activeSession()?.toModel()
        override fun session(sessionId: SessionId): LearningSession? = dao.session(sessionId.value)?.toModel()
        override fun saveSession(session: LearningSession) {
            val base = JSONArray().apply { session.baseSignIds.forEach { put(it.value) } }
            val queue = JSONArray().apply {
                session.queue.forEach { exposure ->
                    put(JSONObject().put("id", exposure.id.value).put("signId", exposure.signId.value).put("repeat", exposure.isRepeat))
                }
            }
            dao.saveSession(SessionRow(session.id.value, session.category?.name, base.toString(), queue.toString(),
                session.cursor, session.status.name, session.startedAt.toString(), session.completedAt?.toString(), session.pendingMeaning?.value, session.mode.name))
        }

        override fun event(eventId: EventId): ReviewEvent? = dao.event(eventId.value)?.let {
            ReviewEvent(EventId(it.id), SessionId(it.sessionId), ExposureId(it.exposureId), SignId(it.signId),
                ReviewChoice.valueOf(it.choice), Instant.parse(it.createdAt), it.voided)
        }
        override fun voidEvent(eventId: EventId) { check(dao.voidEvent(eventId.value) == 1) }
        override fun appendEvent(event: ReviewEvent) {
            dao.appendEvent(ReviewEventRow(event.id.value, event.sessionId.value, event.exposureId.value,
                event.signId.value, event.choice.name, event.createdAt.toString(), event.voided))
        }
        override fun allProgress(): Map<SignId, CardProgress> = dao.allProgress().associate { SignId(it.signId) to it.toModel() }

        private fun ProgressRow.toModel() = CardProgress(LearningState.valueOf(state), knowStreak,
            dueAt?.let(Instant::parse), lastReviewedAt?.let(Instant::parse))

        private fun SessionRow.toModel(): LearningSession {
            val base = JSONArray(baseSignIds)
            val exposures = JSONArray(queue)
            return LearningSession(
                id = SessionId(id),
                category = category?.let(SignCategory::valueOf),
                baseSignIds = (0 until base.length()).map { SignId(base.getString(it)) },
                queue = (0 until exposures.length()).map {
                    val item = exposures.getJSONObject(it)
                    Exposure(ExposureId(item.getString("id")), SignId(item.getString("signId")), item.getBoolean("repeat"))
                },
                cursor = cursor,
                status = SessionStatus.valueOf(status),
                startedAt = Instant.parse(startedAt),
                completedAt = completedAt?.let(Instant::parse),
                pendingMeaning = pendingMeaning?.let(::SignId),
                mode = com.barabara.core.model.SessionMode.valueOf(mode),
            )
        }
    }
}
