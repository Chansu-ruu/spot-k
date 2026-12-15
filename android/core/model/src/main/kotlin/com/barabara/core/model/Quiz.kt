package com.barabara.core.model

enum class QuizMode { MULTIPLE_CHOICE, MATCH }

data class QuizQuestion(
    val signId: SignId,
    val prompt: String,
    val correctAnswer: String,
    val choices: List<String>,
    val hint: String,
) {
    init {
        require(choices.distinct().size == choices.size) { "Quiz choices must be distinct." }
        require(correctAnswer in choices) { "Correct answer must be selectable." }
    }
}

data class QuizResult(
    val total: Int,
    val correct: Int,
    val incorrectSignIds: List<SignId>,
) {
    init {
        require(total >= 0)
        require(correct in 0..total)
        require(incorrectSignIds.distinct().size == incorrectSignIds.size)
    }
}

data class QuizAttempt(val answer: String?, val correct: Boolean, val hintLevel: Int) {
    init { require(hintLevel in 0..2) }
}

data class QuizRun(
    val id: String,
    val mode: QuizMode,
    val questions: List<QuizQuestion>,
    val cursor: Int = 0,
    val attempts: Map<SignId, QuizAttempt> = emptyMap(),
    val hintLevel: Int = 0,
    val originalResult: QuizResult? = null,
    val originalRunId: String? = null,
) {
    init {
        require(id.isNotBlank() && questions.isNotEmpty())
        require(questions.map { it.signId }.distinct().size == questions.size)
        require(cursor in 0..questions.size && hintLevel in 0..2)
        require(attempts.keys.all { id -> questions.any { it.signId == id } })
        require(questions.take(cursor).all { it.signId in attempts })
    }
    val finished get() = cursor == questions.size
    fun result(): QuizResult = QuizResult(questions.size, attempts.values.count { it.correct },
        questions.filter { attempts[it.signId]?.correct != true }.map { it.signId })
}
