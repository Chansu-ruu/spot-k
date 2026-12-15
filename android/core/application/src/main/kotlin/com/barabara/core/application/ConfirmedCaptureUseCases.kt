package com.barabara.core.application

import com.barabara.core.model.CapturedSignCategory
import com.barabara.core.model.TargetRegion
import java.time.Instant

/** Recognition and persistence deliberately have different entry points. */
data class CaptureDraft(
    val requestId: String,
    val imageUri: String,
    val rawText: String,
    val koreanText: String,
    val category: CapturedSignCategory,
    val targetRegion: TargetRegion? = null,
    val segments: List<RecognizedTextSegment> = emptyList(),
) {
    init {
        require(requestId.isNotBlank())
        require(imageUri.isNotBlank())
    }
}

data class ConfirmedCapture(
    val requestId: String,
    val imageUri: String,
    val rawText: String,
    val koreanText: String,
    val category: CapturedSignCategory,
    val capturedAt: Instant,
    val targetRegion: TargetRegion?,
    val contentHash: String? = null,
)

interface ConfirmedCapturePort {
    /** Same request ID and payload returns its original record without inserting again. */
    fun saveConfirmed(capture: ConfirmedCapture): SavedCapture
}

class RecognizeSignUseCase(
    private val recognition: KoreanTextRecognitionPort,
    private val classifier: SignCategoryClassifier,
) {
    fun execute(imageUri: String, requestId: String): CaptureDraft {
        require(imageUri.isNotBlank() && requestId.isNotBlank())
        val result = recognition.recognize(imageUri)
        val segment = result.segments.firstOrNull { it.text.any { c -> c in '가'..'힣' } }
        val selected = segment?.text?.trim() ?: if (result.segments.isEmpty()) result.text.trim() else ""
        return CaptureDraft(requestId, imageUri, result.text, selected, classifier.classify(selected),
            segment?.region ?: if (result.segments.isEmpty()) result.targetRegion else null, result.segments)
    }
}

data class PreparedCapturePhoto(val imageUri: String, val contentHash: String?, val createdNew: Boolean)

interface CapturePhotoPort {
    fun prepare(sourceUri: String): PreparedCapturePhoto
    /** Discards only unreferenced app-owned files, never the external original. */
    fun discard(uri: String)
}

class ConfirmCapturedSignUseCase(
    private val captures: ConfirmedCapturePort,
    private val tiers: TierCalculator,
    private val clock: Clock,
    private val photos: CapturePhotoPort? = null,
) {
    fun execute(draft: CaptureDraft, text: String, category: CapturedSignCategory): CaptureSignResult {
        val confirmed = text.trim()
        require(confirmed.isNotBlank()) { "Enter the Korean text before saving." }
        require(confirmed.codePointCount(0, confirmed.length) <= 100) { "Text must be at most 100 characters." }
        require(confirmed.none { it.isISOControl() }) { "Text must not contain control characters." }
        // A manually changed word no longer has a verified OCR target region.
        val region = draft.targetRegion.takeIf { confirmed == draft.koreanText.trim() }
        val prepared = photos?.prepare(draft.imageUri) ?: PreparedCapturePhoto(draft.imageUri, null, false)
        val saved = try {
            captures.saveConfirmed(ConfirmedCapture(draft.requestId, prepared.imageUri, draft.rawText,
                confirmed, category, clock.now(), region, prepared.contentHash))
        } catch (failure: Exception) {
            if (prepared.createdNew) runCatching { photos?.discard(prepared.imageUri) }
            throw failure
        }
        if (prepared.createdNew && saved.sign.imageUri != prepared.imageUri) runCatching { photos?.discard(prepared.imageUri) }

        return CaptureSignResult(saved.sign, tiers.calculate(saved.totalCount,
            if (saved.isNew) saved.totalCount - 1 else null))
    }
}
