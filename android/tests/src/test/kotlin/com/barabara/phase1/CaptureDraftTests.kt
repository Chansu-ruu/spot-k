package com.barabara.phase1

import com.barabara.core.application.*
import com.barabara.core.model.*
import com.barabara.testfixtures.FixedClock
import java.time.Instant

fun captureDraftTests(): List<Pair<String, () -> Unit>> = listOf(
    "captured_sign_edits_reject_oversized_or_control_text_without_changing_the_record" to {
        var sign = CapturedSign("one", "owned", "약국", CapturedSignCategory.PHARMACY, Instant.EPOCH)
        val store = object : MutableCapturedSignCollectionPort {
            override fun capturedSigns() = listOf(sign)
            override fun update(id: String, koreanText: String, category: CapturedSignCategory): CapturedSign {
                sign = sign.copy(koreanText = koreanText, category = category)
                return sign
            }
            override fun remove(id: String) = Unit
        }
        val edit = UpdateCapturedSignUseCase(store)
        check(runCatching { edit.execute("one", "가".repeat(101), CapturedSignCategory.OTHER) }.isFailure)
        check(runCatching { edit.execute("one", "약국\n카페", CapturedSignCategory.OTHER) }.isFailure)
        check(sign.koreanText == "약국")
    },
    "deleting_a_capture_removes_its_unreferenced_photo_after_the_record" to {
        val sign = CapturedSign("one", "owned", "약국", CapturedSignCategory.PHARMACY, Instant.EPOCH)
        val records = mutableListOf(sign)
        val files = mutableSetOf("owned")
        val store = object : MutableCapturedSignCollectionPort {
            override fun capturedSigns() = records.toList()
            override fun update(id: String, koreanText: String, category: CapturedSignCategory) = error("unused")
            override fun remove(id: String) { records.removeAll { it.id == id } }
        }
        val photos = object : CapturePhotoPort {
            override fun prepare(sourceUri: String) = error("unused")
            override fun discard(uri: String) { check(records.none { it.imageUri == uri }); files.remove(uri) }
        }
        DeleteCapturedSignUseCase(store, photos).execute("one")
        check(records.isEmpty() && files.isEmpty())
    },
    "failed_capture_save_removes_only_the_new_prepared_photo" to {
        val files = mutableSetOf("source")
        val photos = object : CapturePhotoPort {
            override fun prepare(sourceUri: String): PreparedCapturePhoto {
                files.add("owned")
                return PreparedCapturePhoto("owned", "sha", true)
            }
            override fun discard(uri: String) { files.remove(uri) }
        }
        val store = object : ConfirmedCapturePort {
            override fun saveConfirmed(capture: ConfirmedCapture): SavedCapture = error("disk full")
        }
        val draft = CaptureDraft("capture", "source", "약국", "약국", CapturedSignCategory.PHARMACY)
        check(runCatching { ConfirmCapturedSignUseCase(store, TierCalculator(), FixedClock(Instant.EPOCH), photos)
            .execute(draft, draft.koreanText, draft.category) }.isFailure)
        check(files == setOf("source"))
    },
    "capture_records_the_durable_photo_and_fingerprint" to {
        val photos = object : CapturePhotoPort {
            override fun prepare(sourceUri: String) = PreparedCapturePhoto("owned", "sha", true)
            override fun discard(uri: String) = Unit
        }
        var actual: ConfirmedCapture? = null
        val store = object : ConfirmedCapturePort {
            override fun saveConfirmed(capture: ConfirmedCapture): SavedCapture {
                actual = capture
                return SavedCapture(CapturedSign("one", capture.imageUri, capture.koreanText, capture.category, capture.capturedAt), 1)
            }
        }
        val draft = CaptureDraft("capture", "source", "약국", "약국", CapturedSignCategory.PHARMACY)
        val result = ConfirmCapturedSignUseCase(store, TierCalculator(), FixedClock(Instant.EPOCH), photos)
            .execute(draft, draft.koreanText, draft.category)
        check(result.capturedSign.imageUri == "owned" && actual?.contentHash == "sha")
    },
    "recognition_returns_an_editable_draft_without_saving" to {
        val region = TargetRegion(.1, .2, .7, .5)
        val recognizer = object : KoreanTextRecognitionPort {
            override fun recognize(imageUri: String) = RecognizedSignText(
                "동네 약국\nOPEN", region, listOf(RecognizedTextSegment("약국", region)),
            )
        }
        val draft = RecognizeSignUseCase(recognizer, SignCategoryClassifier()).execute("content://photo", "request-1")
        check(draft.koreanText == "약국")
        check(draft.rawText == "동네 약국\nOPEN")
        check(draft.category == CapturedSignCategory.PHARMACY)
        check(draft.targetRegion == region)
    },
    "empty_recognition_keeps_a_draft_for_manual_entry" to {
        val recognizer = object : KoreanTextRecognitionPort {
            override fun recognize(imageUri: String) = RecognizedSignText("")
        }
        val draft = RecognizeSignUseCase(recognizer, SignCategoryClassifier()).execute("content://photo", "request-2")
        check(draft.koreanText.isEmpty())
        check(draft.category == CapturedSignCategory.OTHER)
    },
    "only_confirmed_nonempty_text_is_saved_and_edits_invalidate_old_boxes" to {
        var received: ConfirmedCapture? = null
        val store = object : ConfirmedCapturePort {
            override fun saveConfirmed(capture: ConfirmedCapture): SavedCapture {
                received = capture
                return SavedCapture(CapturedSign(capture.requestId, capture.imageUri, capture.koreanText,
                    capture.category, capture.capturedAt, capture.targetRegion), 1)
            }
        }
        val useCase = ConfirmCapturedSignUseCase(store, TierCalculator(), FixedClock(Instant.EPOCH))
        val draft = CaptureDraft("request-3", "content://photo", "약국", "약국", CapturedSignCategory.PHARMACY,
            TargetRegion(.1, .2, .7, .5))
        check(runCatching { useCase.execute(draft, "  ", draft.category) }.isFailure)
        check(received == null)
        check(runCatching { useCase.execute(draft, "가".repeat(101), draft.category) }.isFailure)
        check(received == null)
        val result = useCase.execute(draft, "  카페  ", CapturedSignCategory.CAFE)
        check(result.capturedSign.koreanText == "카페")
        check(received?.targetRegion == null)
        check(received?.rawText == "약국")
    },
    "duplicate_confirmation_does_not_repeat_a_promotion" to {
        val store = object : ConfirmedCapturePort {
            override fun saveConfirmed(capture: ConfirmedCapture) = SavedCapture(
                CapturedSign(capture.requestId, capture.imageUri, capture.koreanText, capture.category, capture.capturedAt),
                10, isNew = false,
            )
        }
        val draft = CaptureDraft("request-4", "content://photo", "카페", "카페", CapturedSignCategory.CAFE)
        val result = ConfirmCapturedSignUseCase(store, TierCalculator(), FixedClock(Instant.EPOCH))
            .execute(draft, draft.koreanText, draft.category)
        check(result.tierProgress.tier == CollectionTier.SILVER)
        check(!result.tierProgress.isPromotion)
    },
)
