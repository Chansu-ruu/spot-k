package com.barabara.testfixtures

import com.barabara.core.application.Clock
import com.barabara.core.application.IdentifierGenerator
import com.barabara.core.application.LearningRepository
import com.barabara.core.application.LearningTransaction
import com.barabara.core.application.RandomSource
import com.barabara.core.application.SignContentPort
import com.barabara.core.model.CardProgress
import com.barabara.core.model.EventId
import com.barabara.core.model.ExposureId
import com.barabara.core.model.LearningSession
import com.barabara.core.model.ReviewEvent
import com.barabara.core.model.SessionId
import com.barabara.core.model.Sign
import com.barabara.core.model.SignCategory
import com.barabara.core.model.SignId
import java.time.Instant
import java.time.LocalDate

class FixedClock(private var instant: Instant) : Clock {
    override fun now(): Instant = instant
    override fun localDate(): LocalDate = instant.atZone(java.time.ZoneOffset.UTC).toLocalDate()
    fun advanceSeconds(seconds: Long) {
        instant = instant.plusSeconds(seconds)
    }
}

class DeterministicRandom : RandomSource {
    override fun <T> shuffle(values: List<T>): List<T> = values
}

class SequentialIdentifiers : IdentifierGenerator {
    private var sessionNumber = 0
    private var exposureNumber = 0
    private var eventNumber = 0

    override fun newSessionId(): SessionId = SessionId("session-${++sessionNumber}")
    override fun newExposureId(prefix: String): ExposureId = ExposureId("$prefix-${++exposureNumber}")
    override fun newEventId(): EventId = EventId("event-${++eventNumber}")
}

class FixtureContent(private val signs: List<Sign>) : SignContentPort {
    override fun availableSigns(category: SignCategory?): List<Sign> =
        signs.filter { category == null || it.category == category }
}

class InMemoryLearningRepository : LearningRepository {
    private val progresses = linkedMapOf<SignId, CardProgress>()
    private val sessions = linkedMapOf<SessionId, LearningSession>()
    private val events = linkedMapOf<EventId, ReviewEvent>()

    override fun <T> inTransaction(block: LearningTransaction.() -> T): T = Transaction().block()

    fun eventCount(): Int = events.size
    fun progress(signId: SignId): CardProgress = progresses[signId] ?: CardProgress()
    fun seedProgress(signId: SignId, progress: CardProgress) {
        progresses[signId] = progress
    }

    private inner class Transaction : LearningTransaction {
        override fun progressFor(signId: SignId): CardProgress = progresses[signId] ?: CardProgress()
        override fun saveProgress(signId: SignId, progress: CardProgress) { progresses[signId] = progress }
        override fun activeSession(): LearningSession? = sessions.values.singleOrNull { (it.status == com.barabara.core.model.SessionStatus.ACTIVE || it.pendingMeaning != null) }
        override fun session(sessionId: SessionId): LearningSession? = sessions[sessionId]
        override fun saveSession(session: LearningSession) { sessions[session.id] = session }
        override fun event(eventId: EventId): ReviewEvent? = events[eventId]
        override fun voidEvent(eventId: EventId) { events[eventId] = checkNotNull(events[eventId]).copy(voided = true) }
        override fun appendEvent(event: ReviewEvent) { events[event.id] = event }
        override fun allProgress(): Map<SignId, CardProgress> = progresses.toMap()
    }
}
