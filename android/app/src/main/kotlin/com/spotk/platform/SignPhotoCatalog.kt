package com.spotk.platform

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.barabara.core.model.SignId
import com.barabara.core.model.PixelRect
import com.barabara.core.model.PhotoGeometry
import kotlin.math.roundToInt
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class PhotoFrame(
    val bitmap: Bitmap,
    val targetLeft: Float,
    val targetTop: Float,
    val targetRight: Float,
    val targetBottom: Float,
    val credit: String,
)

/** Loads only bundled, offline assets and the prototype's audited coordinates. */
@Singleton
class SignPhotoCatalog @Inject constructor(@param:ApplicationContext private val context: Context) {
    private val entries: JSONObject by lazy {
        context.assets.open("photos/photos.json").bufferedReader().use { JSONObject(it.readText()) }
    }

    fun load(signId: SignId, full: Boolean = false, focus: Boolean = false): PhotoFrame? {
        val key = if (signId.value == "bicycle-storage") "bicycle" else signId.value
        val photo = entries.optJSONObject(key) ?: return null
        val imageName = photo.getString("image")
        require('/' !in imageName && '\\' !in imageName)
        val original = context.assets.open("photos/$imageName").use(BitmapFactory::decodeStream) ?: return null
        val sourceWidth = photo.getInt("width")
        val sourceHeight = photo.getInt("height")
        val box = photo.getJSONArray("box")
        val target = PixelRect(box.getDouble(0), box.getDouble(1), box.getDouble(2), box.getDouble(3))
        val sourceView = if (focus) {
            PhotoGeometry.focusView(target, sourceWidth, sourceHeight)
        } else if (full && !photo.has("fullView")) {
            PixelRect(0.0, 0.0, sourceWidth.toDouble(), sourceHeight.toDouble())
        } else {
            val source = photo.getJSONArray(if (full) "fullView" else "view")
            PixelRect(source.getDouble(0), source.getDouble(1), source.getDouble(2), source.getDouble(3))
        }
        val pixels = PhotoGeometry.rescale(sourceView, sourceWidth, sourceHeight, original.width, original.height)
        val x = pixels.x.roundToInt().coerceIn(0, original.width - 1)
        val y = pixels.y.roundToInt().coerceIn(0, original.height - 1)
        val width = pixels.width.roundToInt().coerceIn(1, original.width - x)
        val height = pixels.height.roundToInt().coerceIn(1, original.height - y)
        val actualView = PixelRect(x.toDouble() * sourceWidth / original.width,
            y.toDouble() * sourceHeight / original.height, width.toDouble() * sourceWidth / original.width,
            height.toDouble() * sourceHeight / original.height)
        val region = PhotoGeometry.relativeToView(target, actualView)
        val cropped = Bitmap.createBitmap(original, x, y, width, height)
        if (cropped !== original) original.recycle()
        return PhotoFrame(
            bitmap = cropped,
            targetLeft = region.left.toFloat(),
            targetTop = region.top.toFloat(),
            targetRight = region.right.toFloat(),
            targetBottom = region.bottom.toFloat(),
            credit = listOf(
                photo.optString("title"), photo.optString("author"), photo.optString("license"),
                photo.optString("licenseUrl"), photo.optString("source"), photo.optString("changes"),
            ).filter { it.isNotBlank() }.joinToString(" · "),
        )
    }
}
