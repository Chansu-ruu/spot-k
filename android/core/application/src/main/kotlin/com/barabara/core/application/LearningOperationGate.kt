package com.barabara.core.application

enum class LearningOperation { RESTORE, START, REVIEW }
data class LearningOperationTicket(val serial: Long, val operation: LearningOperation)

/** Serializes lesson commands and prevents unknown stored state from being replaced. */
class LearningOperationGate {
    private var restored = false
    private var nextSerial = 0L
    private var restoreRequested = false
    private var active: LearningOperationTicket? = null

    @Synchronized fun begin(operation: LearningOperation): LearningOperationTicket? {
        if (active != null) {
            if (operation == LearningOperation.RESTORE) restoreRequested = true
            return null
        }
        if (!restored && operation != LearningOperation.RESTORE) return null
        return LearningOperationTicket(++nextSerial, operation).also { active = it }
    }

    @Synchronized fun finish(ticket: LearningOperationTicket, succeeded: Boolean): Boolean {
        if (active != ticket) return false
        if (ticket.operation == LearningOperation.RESTORE) restored = succeeded
        active = null
        val retryRestore = restoreRequested
        restoreRequested = false
        if (retryRestore) restored = false
        return retryRestore
    }
}
