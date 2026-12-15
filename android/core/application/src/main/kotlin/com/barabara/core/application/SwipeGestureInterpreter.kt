package com.barabara.core.application

import com.barabara.core.model.ReviewChoice

/** Maps a completed card drag to one deliberate review decision. */
class SwipeGestureInterpreter(
    private val commitThreshold: Double = DEFAULT_THRESHOLD,
) {
    init {
        require(commitThreshold in 0.0..1.0)
    }

    fun choiceFor(dragFraction: Double): ReviewChoice? = when {
        dragFraction >= commitThreshold -> ReviewChoice.KNOW
        dragFraction <= -commitThreshold -> ReviewChoice.LEARN
        else -> null
    }

    companion object {
        const val DEFAULT_THRESHOLD = 0.25
    }
}
