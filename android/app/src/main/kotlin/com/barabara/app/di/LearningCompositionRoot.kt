package com.barabara.app.di

import com.barabara.core.application.Clock
import com.barabara.core.application.CommitReviewUseCase
import com.barabara.core.application.IdentifierGenerator
import com.barabara.core.application.LearningRepository
import com.barabara.core.application.RandomSource
import com.barabara.core.application.ReviewSchedulePolicy
import com.barabara.core.application.SessionPlanner
import com.barabara.core.application.SignContentPort
import com.barabara.core.application.StartSessionUseCase

/**
 * Phase 1 verifies constructor injection without a service locator. In the
 * Android application this graph will be supplied by Hilt modules, not called
 * directly by Compose screens.
 */
class LearningCompositionRoot(
    repository: LearningRepository,
    content: SignContentPort,
    clock: Clock,
    identifiers: IdentifierGenerator,
    random: RandomSource,
) {
    private val schedulePolicy = ReviewSchedulePolicy()
    private val planner = SessionPlanner(random)

    val startSession = StartSessionUseCase(repository, content, clock, identifiers, planner)
    val commitReview = CommitReviewUseCase(repository, clock, identifiers, schedulePolicy)
}
