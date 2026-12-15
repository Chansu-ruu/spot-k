package com.barabara.core.application

import com.barabara.core.model.LearningSession
import com.barabara.core.model.SessionStatus
import com.barabara.core.model.SignCategory
import com.barabara.core.model.SessionMode
import com.barabara.core.model.LearningState

class StartSessionUseCase(
    private val repository: LearningRepository,
    private val content: SignContentPort,
    private val clock: Clock,
    private val identifiers: IdentifierGenerator,
    private val planner: SessionPlanner,
) {
    fun execute(category: SignCategory?, limit: Int = SessionPlanner.DEFAULT_LIMIT,
        replaceActive: Boolean = false, savedOnly: Boolean = false): LearningSession =
        repository.inTransaction {
            require(limit > 0)
            val existing = activeSession()
            if (!replaceActive && existing != null && (existing.status == SessionStatus.ACTIVE || existing.pendingMeaning != null)) return@inTransaction existing

            val signs = content.availableSigns(category).filter { it.isActive }
            val progress = allProgress()
            var mode = if (savedOnly) SessionMode.SAVED else SessionMode.NORMAL
            val planned = if (savedOnly) signs.filter { progress[it.id]?.state == LearningState.LEARNING }
                .sortedByDescending { progress[it.id]?.lastReviewedAt }.map { it.id } else planner.planBaseSignIds(
                signs = signs,
                progress = progress,
                now = clock.now(),
                limit = limit,
            )
            val signIds = if (!savedOnly && planned.isEmpty() && signs.isNotEmpty()) {
                mode = SessionMode.PRACTICE
                signs.take(limit).map { it.id }
            } else planned
            if (existing != null && replaceActive) saveSession(existing.copy(status = SessionStatus.ABANDONED,
                completedAt = null, pendingMeaning = null))
            val startedAt = clock.now()
            val queue = planner.initialQueue(signIds, identifiers)
            val isEmpty = queue.isEmpty()
            val session = LearningSession(
                id = identifiers.newSessionId(),
                category = category,
                baseSignIds = signIds,
                queue = queue,
                status = if (isEmpty) SessionStatus.COMPLETED else SessionStatus.ACTIVE,
                startedAt = startedAt,
                completedAt = if (isEmpty) startedAt else null,
                mode = mode,
            )
            saveSession(session)
            session
        }
}

/** Reads an unfinished lesson without creating or mutating a session. */
class LoadActiveSessionUseCase(
    private val repository: LearningRepository,
) {
    fun execute(): LearningSession? = repository.inTransaction { activeSession() }
}
