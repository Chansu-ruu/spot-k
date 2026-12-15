package com.barabara.core.application

import com.barabara.core.model.*

interface QuizRunPort {
    fun load(): QuizRun?
    /** Atomic replacement. Completed original runs remain separately available in history. */
    fun save(run: QuizRun)
    fun history(): List<QuizRun>
}

object QuizRules {
    fun answer(run: QuizRun, answer: String?): QuizRun {
        val question = run.questions.getOrNull(run.cursor) ?: return run
        if (question.signId in run.attempts) return run
        if (answer != null && (answer !in question.choices || answer in eliminated(run))) return run
        return run.copy(attempts = run.attempts + (question.signId to
            QuizAttempt(answer, answer == question.correctAnswer, run.hintLevel)))
    }

    fun next(run: QuizRun): QuizRun {
        val question = run.questions.getOrNull(run.cursor) ?: return run
        if (question.signId !in run.attempts) return run
        return run.copy(cursor = run.cursor + 1, hintLevel = 0)
    }

    fun hint(run: QuizRun): QuizRun {
        val question = run.questions.getOrNull(run.cursor) ?: return run
        if (question.signId in run.attempts || run.hintLevel == 2) return run
        return run.copy(hintLevel = run.hintLevel + 1)
    }

    fun eliminated(run: QuizRun): List<String> {
        if (run.hintLevel < 2) return emptyList()
        return run.questions.getOrNull(run.cursor)?.let { question ->
            question.choices.filter { it != question.correctAnswer }.take(if (run.mode == QuizMode.MATCH) 2 else 1)
        }.orEmpty()
    }

    fun retry(run: QuizRun, id: String): QuizRun {
        require(run.finished)
        val wrong = run.result().incorrectSignIds
        require(wrong.isNotEmpty())
        return QuizRun(id, run.mode, run.questions.filter { it.signId in wrong },
            originalResult = run.originalResult ?: run.result(), originalRunId = run.originalRunId ?: run.id)
    }
}
