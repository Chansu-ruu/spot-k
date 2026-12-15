package com.barabara.core.application

import com.barabara.core.model.CardProgress
import com.barabara.core.model.EventId
import com.barabara.core.model.ExposureId
import com.barabara.core.model.LearningSession
import com.barabara.core.model.ReviewEvent
import com.barabara.core.model.SessionId
import com.barabara.core.model.Sign
import com.barabara.core.model.SignCardContent
import com.barabara.core.model.SignCategory
import com.barabara.core.model.SignId
import java.time.Instant
import java.time.LocalDate

interface Clock {
    fun now(): Instant
    fun localDate(): LocalDate
}

interface RandomSource {
    fun <T> shuffle(values: List<T>): List<T>
}

interface IdentifierGenerator {
    fun newSessionId(): SessionId
    fun newExposureId(prefix: String): ExposureId
    fun newEventId(): EventId
}

interface SignContentPort {
    fun availableSigns(category: SignCategory?): List<Sign>
}

interface SignCardContentPort {
    fun cardFor(signId: SignId): SignCardContent?
}

interface SignCatalogPort : SignContentPort, SignCardContentPort {
    fun cards(): List<SignCardContent>
}

interface LearningTransaction {
    fun progressFor(signId: SignId): CardProgress
    fun saveProgress(signId: SignId, progress: CardProgress)
    fun activeSession(): LearningSession?
    fun session(sessionId: SessionId): LearningSession?
    fun saveSession(session: LearningSession)
    fun event(eventId: EventId): ReviewEvent?
    fun voidEvent(eventId: EventId)
    fun appendEvent(event: ReviewEvent)
    fun allProgress(): Map<SignId, CardProgress>
}

interface LearningRepository {
    fun <T> inTransaction(block: LearningTransaction.() -> T): T
}
