package com.barabara.core.application

import com.barabara.core.model.CapturedSignCategory
import com.barabara.core.model.CollectionTier
import com.barabara.core.model.TierProgress
import java.text.Normalizer
import java.util.Locale

/** Offline, explainable category classifier. OCR is supplied through a port in a later phase. */
class SignCategoryClassifier {
    private val rules = listOf(
        CapturedSignCategory.CAFE to listOf("카페", "커피", "디저트", "베이커리", "빵", "스타벅스"),
        CapturedSignCategory.RESTAURANT to listOf("식당", "집", "찌개", "고기", "치킨", "갈비", "분식", "밥", "국밥"),
        CapturedSignCategory.PHARMACY to listOf("약국", "의원", "병원", "내과", "치과", "약"),
        CapturedSignCategory.MART to listOf("마트", "편의점", "슈퍼", "gs25", "cu"),
        CapturedSignCategory.BEAUTY to listOf("미용실", "헤어", "뷰티", "네일", "살롱"),
        CapturedSignCategory.ENTERTAINMENT to listOf("노래방", "pc방", "당구장", "코인노래연습장"),
        CapturedSignCategory.TRANSPORT to listOf("역", "정류장", "주차장"),
    )

    fun classify(extractedText: String): CapturedSignCategory {
        val normalized = Normalizer.normalize(extractedText, Normalizer.Form.NFKC).lowercase(Locale.ROOT)
        val compact = normalized.replace(Regex("\\s+"), "")
        val koreanTokens = Regex("[가-힣]+").findAll(normalized).map { it.value }.toList()
        return rules.flatMap { (category, keywords) -> keywords.map { category to it } }
            .filter { (_, keyword) ->
                when {
                    keyword == "약" -> koreanTokens.any { it == "약" }
                    keyword == "역" -> koreanTokens.any { it.endsWith("역") && it !in setOf("지역", "무역", "영역", "병역", "반역") }
                    keyword == "집" -> koreanTokens.any { it.endsWith("집") && it !in setOf("수집", "모집", "편집", "전집") }
                    keyword in setOf("cu", "gs25", "pc방") ->
                        Regex("(?<![a-z0-9])${Regex.escape(keyword)}(?![a-z0-9])").containsMatchIn(normalized)
                    else -> compact.contains(keyword.replace(" ", ""))
                }
            }
            .maxByOrNull { (_, keyword) -> keyword.length }
            ?.first ?: CapturedSignCategory.OTHER
    }
}

class TierCalculator {
    fun calculate(totalCaptures: Int, previousTotalCaptures: Int? = null): TierProgress {
        require(totalCaptures >= 0) { "Capture count cannot be negative." }
        val tier = CollectionTier.entries.last { totalCaptures >= it.minimumCaptures }
        val previousTier = previousTotalCaptures?.let {
            require(it >= 0) { "Previous capture count cannot be negative." }
            CollectionTier.entries.last { tier -> it >= tier.minimumCaptures }
        }
        val next = tier.nextTierAt
        val progress = if (next == null) 100 else {
            ((totalCaptures - tier.minimumCaptures).toDouble() / (next - tier.minimumCaptures) * 100)
                .toInt()
                .coerceIn(0, 100)
        }
        return TierProgress(
            tier = tier,
            totalCaptures = totalCaptures,
            minimumCaptures = tier.minimumCaptures,
            nextTierAt = next,
            progressPercent = progress,
            isPromotion = previousTier != null && tier.minimumCaptures > previousTier.minimumCaptures,
        )
    }
}
