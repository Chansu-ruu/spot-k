package com.barabara.core.application

import com.barabara.core.model.Exposure
import com.barabara.core.model.ExposureId
import com.barabara.core.model.SignId

object RepeatScheduler {
    /** Inserts one review after three other cards, or at the end if fewer remain. */
    fun scheduleAfterThreeOthers(
        queue: List<Exposure>,
        currentCursor: Int,
        signId: SignId,
        repeatId: ExposureId,
    ): List<Exposure> {
        require(currentCursor in queue.indices) { "Current cursor must refer to a queued exposure." }
        if (queue.any { it.signId == signId && it.isRepeat }) return queue
        val insertAt = minOf(currentCursor + 4, queue.size)
        return queue.toMutableList().also { it.add(insertAt, Exposure(repeatId, signId, isRepeat = true)) }
    }
}
