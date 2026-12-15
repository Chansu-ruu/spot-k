package com.spotk

import com.barabara.core.application.*
import com.barabara.core.model.*
import org.junit.Assert.*
import org.junit.Test

class SpecificationRulesTest {
    @Test fun tierBoundariesMatchLatestPrototype() {
        val calculator = TierCalculator()
        listOf(0 to CollectionTier.BRONZE, 9 to CollectionTier.BRONZE, 10 to CollectionTier.SILVER,
            24 to CollectionTier.SILVER, 25 to CollectionTier.GOLD, 44 to CollectionTier.GOLD,
            45 to CollectionTier.PLATINUM, 69 to CollectionTier.PLATINUM, 70 to CollectionTier.DIAMOND)
            .forEach { (count, tier) -> assertEquals(tier, calculator.calculate(count).tier) }
        assertEquals(25, calculator.calculate(30).progressPercent)
        assertFalse(calculator.calculate(70).isPromotion)
        assertTrue(calculator.calculate(70, 69).isPromotion)
    }

    @Test fun shortKeywordsDoNotClassifyUnrelatedKoreanWords() {
        val classifier = SignCategoryClassifier()
        listOf("약속", "지역", "무역", "수집", "편집").forEach {
            assertEquals(it, CapturedSignCategory.OTHER, classifier.classify(it))
        }
        assertEquals(CapturedSignCategory.PHARMACY, classifier.classify("우리 약국"))
        assertEquals(CapturedSignCategory.TRANSPORT, classifier.classify("홍대입구역"))
        assertEquals(CapturedSignCategory.MART, classifier.classify("ＧＳ２５"))
    }

    @Test fun recognitionDoesNotPersistAndSelectsOneKoreanSegment() {
        val selected = TargetRegion(.2, .3, .7, .5)
        val port = object : KoreanTextRecognitionPort {
            override fun recognize(imageUri: String) = RecognizedSignText("OPEN\n약국", segments = listOf(
                RecognizedTextSegment("OPEN", null), RecognizedTextSegment("약국", selected)))
        }
        val draft = RecognizeSignUseCase(port, SignCategoryClassifier()).execute("content://photo", "one")
        assertEquals("약국", draft.koreanText)
        assertEquals(selected, draft.targetRegion)
        assertEquals("OPEN\n약국", draft.rawText)
    }

    @Test fun englishOnlyImageLeavesTextForUserConfirmation() {
        val port = object : KoreanTextRecognitionPort {
            override fun recognize(imageUri: String) = RecognizedSignText("OPEN", segments = listOf(
                RecognizedTextSegment("OPEN", null)))
        }
        assertEquals("", RecognizeSignUseCase(port, SignCategoryClassifier())
            .execute("content://photo", "two").koreanText)
    }
}
