package com.spotk.platform

import com.barabara.core.application.CapturedSignPort
import com.barabara.core.application.CapturedSignCollectionPort
import com.barabara.core.application.MutableCapturedSignCollectionPort
import com.barabara.core.application.SavedCapture
import com.barabara.core.application.ConfirmedCapture
import com.barabara.core.application.ConfirmedCapturePort
import com.barabara.core.model.CapturedSign
import com.barabara.core.model.CapturedSignCategory
import com.barabara.core.model.TargetRegion
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Callable

/**
 * Room adapter for the learner-owned sign collection. Insertion and counting
 * happen in one SQLite transaction so a tier calculation never observes a
 * stale total when captures are submitted in rapid succession.
 */
class RoomCapturedSignRepository(private val database: LearningDatabase) : CapturedSignPort, MutableCapturedSignCollectionPort, ConfirmedCapturePort {
    override fun saveConfirmed(capture: ConfirmedCapture): SavedCapture = database.runInTransaction(Callable {
        val dao = database.learningDao()
        val existing = dao.capturedSign(capture.requestId)
        if (existing != null) {
            check(existing.imageUri == capture.imageUri && existing.koreanText == capture.koreanText &&
                existing.category == capture.category.name) { "This request was already saved with different values." }
            return@Callable SavedCapture(toModel(existing), dao.capturedSignCount(), isNew = false)
        }
        capture.contentHash?.let { hash ->
            dao.matchingCapture(hash, capture.koreanText)?.let { duplicate ->
                return@Callable SavedCapture(toModel(duplicate), dao.capturedSignCount(), isNew = false)
            }
        }
        require(capture.koreanText.isNotBlank())
        dao.saveCapturedSign(CapturedSignRow(capture.requestId, capture.imageUri, capture.koreanText,
            capture.category.name, capture.capturedAt.toString(), capture.targetRegion?.left,
            capture.targetRegion?.top, capture.targetRegion?.right, capture.targetRegion?.bottom, capture.rawText, capture.contentHash))
        SavedCapture(toModel(checkNotNull(dao.capturedSign(capture.requestId))), dao.capturedSignCount())
    })
    override fun save(
        imageUri: String,
        koreanText: String,
        category: CapturedSignCategory,
        capturedAt: Instant,
        targetRegion: TargetRegion?,
    ): SavedCapture = database.runInTransaction(Callable {
        val sign = CapturedSign(
            id = UUID.randomUUID().toString(),
            imageUri = imageUri,
            koreanText = koreanText,
            category = category,
            capturedAt = capturedAt,
            targetRegion = targetRegion,
        )
        database.learningDao().saveCapturedSign(
            CapturedSignRow(
                id = sign.id,
                imageUri = sign.imageUri,
                koreanText = sign.koreanText,
                category = sign.category.name,
                capturedAt = sign.capturedAt.toString(),
                targetLeft = targetRegion?.left,
                targetTop = targetRegion?.top,
                targetRight = targetRegion?.right,
                targetBottom = targetRegion?.bottom,
            ),
        )
        SavedCapture(sign, database.learningDao().capturedSignCount())
    })

    override fun capturedSigns(): List<CapturedSign> = database.learningDao().capturedSigns().map(::toModel)

    override fun update(id: String, koreanText: String, category: CapturedSignCategory): CapturedSign = database.runInTransaction(Callable {
        check(database.learningDao().updateCapturedSign(id, koreanText, category.name) == 1) { "Captured sign was not found." }
        toModel(checkNotNull(database.learningDao().capturedSign(id)))
    })

    override fun remove(id: String) {
        check(database.learningDao().deleteCapturedSign(id) == 1) { "Captured sign was not found." }
    }

    private fun toModel(row: CapturedSignRow): CapturedSign =
        CapturedSign(
            id = row.id,
            imageUri = row.imageUri,
            koreanText = row.koreanText,
            category = CapturedSignCategory.valueOf(row.category),
            capturedAt = Instant.parse(row.capturedAt),
            targetRegion = row.targetLeft?.let { left ->
                val top = row.targetTop
                val right = row.targetRight
                val bottom = row.targetBottom
                if (top != null && right != null && bottom != null) TargetRegion(left, top, right, bottom) else null
            },
        )
}
