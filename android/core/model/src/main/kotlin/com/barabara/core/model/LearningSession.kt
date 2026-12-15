package com.barabara.core.model

import java.time.Instant

data class Exposure(
    val id: ExposureId,
    val signId: SignId,
    val isRepeat: Boolean = false,
)

enum class SessionStatus { ACTIVE, COMPLETED, ABANDONED }
enum class SessionMode { NORMAL, SAVED, PRACTICE }

data class LearningSession(
    val id: SessionId,
    val category: SignCategory?,
    val baseSignIds: List<SignId>,
    val queue: List<Exposure>,
    val cursor: Int = 0,
    val status: SessionStatus = SessionStatus.ACTIVE,
    val startedAt: Instant,
    val completedAt: Instant? = null,
    val pendingMeaning: SignId? = null,
    val mode: SessionMode = SessionMode.NORMAL,
) {
    init {
        require(baseSignIds.distinct().size == baseSignIds.size) { "Base signs must be unique." }
        require(queue.filterNot { it.isRepeat }.map { it.signId } == baseSignIds) {
            "The queue must preserve the base sign sequence."
        }
        require(cursor in 0..queue.size) { "Cursor must point to the queue or its end." }
        require(pendingMeaning == null || pendingMeaning in baseSignIds)
        require(status != SessionStatus.ACTIVE || queue.isNotEmpty()) {
            "An active session must expose at least one card."
        }
        require((status == SessionStatus.COMPLETED) == (completedAt != null)) {
            "Only completed sessions have a completion timestamp."
        }
    }

    fun currentExposure(): Exposure? = queue.getOrNull(cursor)

    fun advance(updatedQueue: List<Exposure>, completedAt: Instant): LearningSession {
        require(status == SessionStatus.ACTIVE) { "Only active sessions can advance." }
        val nextCursor = cursor + 1
        val finished = nextCursor >= updatedQueue.size
        return copy(
            queue = updatedQueue,
            cursor = nextCursor,
            status = if (finished) SessionStatus.COMPLETED else SessionStatus.ACTIVE,
            completedAt = if (finished) completedAt else null,
        )
    }
}

data class ReviewEvent(
    val id: EventId,
    val sessionId: SessionId,
    val exposureId: ExposureId,
    val signId: SignId,
    val choice: ReviewChoice,
    val createdAt: Instant,
    val voided: Boolean = false,
)
