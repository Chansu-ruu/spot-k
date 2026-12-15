package com.barabara.core.model

/** Versioned, locale-ready material for one sign card. */
data class SignCardContent(
    val sign: Sign,
    val imageAssetName: String?,
    val pronunciation: String,
    val englishMeaning: String,
    val japaneseMeaning: String,
    val englishContext: String = englishMeaning,
    val japaneseContext: String = japaneseMeaning,
    val englishHint: String = englishMeaning,
    val japaneseHint: String = japaneseMeaning,
) {
    init {
        require(imageAssetName == null || imageAssetName.isNotBlank())
        require(pronunciation.isNotBlank())
        require(englishMeaning.isNotBlank())
        require(japaneseMeaning.isNotBlank())
    }
}
