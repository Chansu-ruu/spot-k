package com.barabara.core.application

import com.barabara.core.model.CardProgress
import com.barabara.core.model.Difficulty
import com.barabara.core.model.Exposure
import com.barabara.core.model.LearningState
import com.barabara.core.model.Sign
import com.barabara.core.model.SignId
import java.time.Instant

class SessionPlanner(
    private val random: RandomSource,
) {
    fun planBaseSignIds(
        signs: List<Sign>,
        progress: Map<SignId, CardProgress>,
        now: Instant,
        limit: Int = DEFAULT_LIMIT,
    ): List<SignId> {
        require(limit > 0) { "Session limit must be positive." }
        val active = signs.filter { it.isActive }
        val due = active
            .filter { sign -> progress[sign.id]?.dueAt?.let { !it.isAfter(now) } == true }
            .sortedWith(compareBy({ progress.getValue(it.id).dueAt }, { it.id.value }))
            .take(limit)

        if (due.size == limit) return due.map { it.id }

        val needed = limit - due.size
        val newSigns = active.filter {
            (progress[it.id]?.state ?: LearningState.NEW) == LearningState.NEW
        }
        val easy = random.shuffle(newSigns.filter { it.difficulty == Difficulty.EASY })
        val medium = random.shuffle(newSigns.filter { it.difficulty == Difficulty.MEDIUM })
        return (due + easy + medium).distinctBy { it.id }.take(needed + due.size).map { it.id }
    }

    fun initialQueue(signIds: List<SignId>, ids: IdentifierGenerator): List<Exposure> =
        signIds.map { signId -> Exposure(ids.newExposureId("base"), signId) }

    companion object {
        const val DEFAULT_LIMIT = 10
    }
}
