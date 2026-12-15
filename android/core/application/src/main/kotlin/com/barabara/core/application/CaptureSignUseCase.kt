package com.barabara.core.application

import com.barabara.core.model.CapturedSign
import com.barabara.core.model.CapturedSignCategory
import com.barabara.core.model.TierProgress
import com.barabara.core.model.TargetRegion
import java.time.Instant

interface KoreanTextRecognitionPort {
    /** Platform adapters never upload an image without user consent. */
    fun recognize(imageUri: String): RecognizedSignText
}

data class RecognizedSignText(
    val text: String,
    val targetRegion: TargetRegion? = null,
    val segments: List<RecognizedTextSegment> = emptyList(),
)

data class RecognizedTextSegment(val text: String, val region: TargetRegion?)

interface CapturedSignPort {
    /** Save and read the count in one transaction, so concurrent captures cannot race. */
    fun save(
        imageUri: String,
        koreanText: String,
        category: CapturedSignCategory,
        capturedAt: Instant,
        targetRegion: TargetRegion?,
    ): SavedCapture
}

interface CapturedSignCollectionPort {
    /** Most recently captured signs first. */
    fun capturedSigns(): List<CapturedSign>
}

interface MutableCapturedSignCollectionPort : CapturedSignCollectionPort {
    fun update(id: String, koreanText: String, category: CapturedSignCategory): CapturedSign
    fun remove(id: String)
}

class LoadCapturedSignCollectionUseCase(
    private val collection: CapturedSignCollectionPort,
) {
    fun execute(): List<CapturedSign> = collection.capturedSigns()
}

class UpdateCapturedSignUseCase(private val collection: MutableCapturedSignCollectionPort) {
    fun execute(id: String, koreanText: String, category: CapturedSignCategory): CapturedSign {
        val clean = koreanText.trim()
        require(clean.isNotBlank()) { "Recognized text cannot be blank." }
        require(clean.codePointCount(0, clean.length) <= 100 && clean.none { it.isISOControl() }) { "Enter up to 100 characters on one line." }
        return collection.update(id, clean, category)
    }
}

class DeleteCapturedSignUseCase(private val collection: MutableCapturedSignCollectionPort, private val photos: CapturePhotoPort? = null) {
    fun execute(id: String) {
        val sign = collection.capturedSigns().firstOrNull { it.id == id } ?: error("Captured sign was not found.")
        collection.remove(id)
        runCatching { photos?.discard(sign.imageUri) }
    }
}

data class SavedCapture(val sign: CapturedSign, val totalCount: Int, val isNew: Boolean = true) {
    init { require(totalCount > 0) }
}

data class CaptureSignResult(
    val capturedSign: CapturedSign,
    val tierProgress: TierProgress,
)

/** The transaction boundary belongs to the persistence adapter in the Room phase. */
class CaptureSignUseCase(
    private val textRecognition: KoreanTextRecognitionPort,
    private val capturedSigns: CapturedSignPort,
    private val classifier: SignCategoryClassifier,
    private val tierCalculator: TierCalculator,
    private val clock: Clock,
) {
    fun execute(imageUri: String): CaptureSignResult {
        require(imageUri.isNotBlank()) { "An image URI is required." }
        val recognition = textRecognition.recognize(imageUri)
        val text = recognition.text.trim()
        require(text.isNotBlank()) { "No text was recognized. Confirm the text before saving." }
        val category = classifier.classify(text)
        val saved = capturedSigns.save(imageUri, text, category, clock.now(), recognition.targetRegion)
        return CaptureSignResult(saved.sign, tierCalculator.calculate(saved.totalCount, saved.totalCount - 1))
    }
}
