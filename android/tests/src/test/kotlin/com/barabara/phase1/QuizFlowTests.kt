package com.barabara.phase1

import com.barabara.core.application.*
import com.barabara.core.model.*
import com.spotk.platform.BundledSignContentAdapter

fun quizFlowTests(): List<Pair<String, () -> Unit>> = listOf(
    "elevator_matching_accepts_the_word_visible_in_the_photo" to {
        val catalog = com.spotk.platform.BundledSignContentAdapter()
        val card = checkNotNull(catalog.cardFor(SignId("elevator")))
        val question = QuizEngine().questionFor(card, catalog.cards(), LocaleTag.english(), QuizMode.MATCH)
        check(question.correctAnswer == "엘리베이터")
    },
    "photo_quiz_has_three_answers_and_does_not_reveal_korean_target" to {
        val cards = BundledSignContentAdapter().cards()
        val question = QuizEngine().questionFor(cards.first(), cards)
        check(question.choices.size == 3)
        check(!question.prompt.contains(cards.first().sign.targetTextKo))
    },
    "quiz_answers_are_idempotent_and_original_score_survives_retry" to {
        val cards = BundledSignContentAdapter().cards()
        val questions = cards.take(6).map { QuizEngine().questionFor(it, cards) }
        var run = QuizRun("quiz-1", QuizMode.MULTIPLE_CHOICE, questions)
        questions.forEachIndexed { index, question ->
            run = QuizRules.answer(run, if (index == 5) null else question.correctAnswer)
            check(QuizRules.answer(run, question.correctAnswer) == run)
            run = QuizRules.next(run)
        }
        check(run.result().correct == 5 && run.result().total == 6)
        val retry = QuizRules.retry(run, "quiz-2")
        check(retry.questions.size == 1)
        check(retry.originalResult?.correct == 5)
        val fixed = QuizRules.next(QuizRules.answer(retry, retry.questions.first().correctAnswer))
        check(fixed.result().correct == 1)
        check(fixed.originalResult?.total == 6)
    },
    "hint_is_bounded_and_removed_options_cannot_be_submitted" to {
        val cards = BundledSignContentAdapter().cards()
        val q = QuizEngine().questionFor(cards.first(), cards)
        var run = QuizRun("quiz-3", QuizMode.MULTIPLE_CHOICE, listOf(q))
        run = QuizRules.hint(QuizRules.hint(run))
        check(QuizRules.hint(run) == run)
        val removed = QuizRules.eliminated(run).single()
        check(QuizRules.answer(run, removed) == run)
        check(QuizRules.answer(run, q.correctAnswer).attempts[q.signId]?.hintLevel == 2)
    },
)
