package com.barabara.core.application

import com.barabara.core.model.QuizQuestion
import com.barabara.core.model.QuizResult
import com.barabara.core.model.QuizMode
import com.barabara.core.model.LocaleTag
import com.barabara.core.model.SignCardContent
import com.barabara.core.model.SignId
import com.barabara.core.model.SignCategory

/** Generates deterministic answer sets; the UI decides whether they are tapped or dragged. */
class QuizEngine {
    fun questionFor(
        card: SignCardContent,
        candidates: List<SignCardContent>,
        locale: LocaleTag = LocaleTag.english(),
        mode: QuizMode = QuizMode.MULTIPLE_CHOICE,
    ): QuizQuestion {
        fun meaning(content: SignCardContent) =
            if (locale.resolvedForContent().language == "ja") content.japaneseMeaning else content.englishMeaning
        fun answer(content: SignCardContent) =
            if (mode == QuizMode.MATCH) content.sign.targetTextKo else meaning(content)
        val correctAnswer = answer(card)
        val distractors = candidates
            .asSequence()
            .sortedBy { if (it.sign.category == card.sign.category) 0 else 1 }
            .filter { it.sign.id != card.sign.id }
            .map(::answer)
            .filter { it != correctAnswer }
            .distinct()
            .take(if (mode == QuizMode.MULTIPLE_CHOICE) 2 else 3)
            .toList()
        val choices = (listOf(correctAnswer) + distractors).sorted()
        return QuizQuestion(
            signId = card.sign.id,
            prompt = if (mode == QuizMode.MATCH) {
                if (locale.resolvedForContent().language == "ja") card.japaneseContext else card.englishContext
            } else if (locale.resolvedForContent().language == "ja") "赤い枠の言葉はどんな意味？" else "What does the outlined word mean?",
            correctAnswer = correctAnswer,
            choices = choices,
            hint = if (locale.resolvedForContent().language == "ja") card.japaneseHint else card.englishHint,
        )
    }

    fun result(answers: Map<SignId, String>, questions: List<QuizQuestion>): QuizResult {
        require(questions.map { it.signId }.distinct().size == questions.size) { "Quiz questions must have unique sign IDs." }
        val wrong = questions.filter { answers[it.signId] != it.correctAnswer }.map { it.signId }
        return QuizResult(
            total = questions.size,
            correct = questions.size - wrong.size,
            incorrectSignIds = wrong,
        )
    }

    private fun categoryHint(category: SignCategory, locale: LocaleTag): String {
        val japanese = locale.resolvedForContent().language == "ja"
        val label = when (category) {
            SignCategory.FOOD_AND_CAFES -> if (japanese) "食事・カフェ" else "food and cafés"
            SignCategory.SHOPPING -> if (japanese) "買い物" else "shopping"
            SignCategory.GETTING_AROUND -> if (japanese) "交通・移動" else "getting around"
            SignCategory.SERVICES -> if (japanese) "サービス" else "services"
            SignCategory.FACILITIES -> if (japanese) "施設" else "facilities"
            SignCategory.OPENING_AND_NOTICES -> if (japanese) "営業・お知らせ" else "notices"
        }
        return if (japanese) "ヒント：$label に関する看板です。" else "Hint: this sign relates to $label."
    }
}
