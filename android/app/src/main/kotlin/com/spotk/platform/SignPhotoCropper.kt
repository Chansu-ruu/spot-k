package com.spotk.platform

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.net.toUri
import androidx.core.content.FileProvider
import java.io.File
import kotlin.math.roundToInt
import com.barabara.core.model.PhotoGeometry

data class SignCrop(val horizontal: Float, val vertical: Float, val zoom: Float) {
    init {
        require(horizontal in -1f..1f)
        require(vertical in -1f..1f)
        require(zoom in 1f..2.5f)
    }
}

/** Creates a small, local JPEG crop. The original photo is never uploaded. */
class SignPhotoCropper(private val context: Context, private val folderName: String = "captured_signs") {
    fun crop(sourceUri: String, crop: SignCrop): String {
        val original = LocalImageDecoder.decode(context, sourceUri.toUri())
        val region = PhotoGeometry.cropRegion(crop.horizontal.toDouble(), crop.vertical.toDouble(), crop.zoom.toDouble())
        val width = ((region.right - region.left) * original.width).roundToInt().coerceIn(1, original.width)
        val height = ((region.bottom - region.top) * original.height).roundToInt().coerceIn(1, original.height)
        val maxX = (original.width - width).coerceAtLeast(0)
        val maxY = (original.height - height).coerceAtLeast(0)
        val left = (((crop.horizontal + 1f) / 2f) * maxX).roundToInt().coerceIn(0, maxX)
        val top = (((crop.vertical + 1f) / 2f) * maxY).roundToInt().coerceIn(0, maxY)
        val image = Bitmap.createBitmap(original, left, top, width, height)
        if (image !== original) original.recycle()
        val file = File(context.filesDir, folderName).apply { mkdirs() }
            .let { File.createTempFile("spotk-crop-", ".jpg", it) }
        try {
            file.outputStream().use { check(image.compress(Bitmap.CompressFormat.JPEG, 92, it)) }
            return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file).toString()
        } catch (error: Exception) {
            file.delete()
            throw error
        } finally { image.recycle() }
    }
}
