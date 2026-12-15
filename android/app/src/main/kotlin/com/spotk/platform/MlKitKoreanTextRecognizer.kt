package com.spotk.platform

import android.content.Context
import androidx.core.net.toUri
import com.barabara.core.application.KoreanTextRecognitionPort
import com.barabara.core.application.RecognizedSignText
import com.barabara.core.application.RecognizedTextSegment
import com.barabara.core.model.TargetRegion
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import java.util.concurrent.TimeUnit

/**
 * On-device Korean OCR adapter. The bundled model makes no network request and
 * the raw image never leaves the user's device. Call it on a worker dispatcher.
 */
class MlKitKoreanTextRecognizer(
    private val context: Context,
) : KoreanTextRecognitionPort, AutoCloseable {
    private val recognizer = TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())

    override fun recognize(imageUri: String): RecognizedSignText {
        check(android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) { "OCR must run off the UI thread." }
        val bitmap = LocalImageDecoder.decode(context, imageUri.toUri())
        val image = InputImage.fromBitmap(bitmap, 0)
        // A timeout does not stop ML Kit. Recycle only when its task really finishes.
        val task = try { recognizer.process(image) } catch (error: Exception) { bitmap.recycle(); throw error }
        task.addOnCompleteListener(java.util.concurrent.Executor { it.run() }) { bitmap.recycle() }
        val result = Tasks.await(task, 20, TimeUnit.SECONDS)
        val rotated = image.rotationDegrees % 180 != 0
        val width = if (rotated) image.height else image.width
        val height = if (rotated) image.width else image.height
        require(width > 0 && height > 0)
        val segments = result.textBlocks.flatMap { it.lines }.map { line ->
            val region = line.boundingBox?.let { box ->
                val left = box.left.coerceIn(0, width - 1)
                val top = box.top.coerceIn(0, height - 1)
                val right = box.right.coerceIn(left + 1, width)
                val bottom = box.bottom.coerceIn(top + 1, height)
                TargetRegion(left.toDouble() / width, top.toDouble() / height,
                    right.toDouble() / width, bottom.toDouble() / height)
            }
            RecognizedTextSegment(line.text, region)
        }
        return RecognizedSignText(result.text, segments.firstOrNull()?.region, segments)
    }

    override fun close() = recognizer.close()
}
