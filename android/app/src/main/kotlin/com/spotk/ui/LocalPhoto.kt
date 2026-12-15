package com.spotk.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.net.toUri
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.barabara.core.model.TargetRegion
import androidx.compose.ui.unit.dp
import com.spotk.platform.LocalImageDecoder
import com.barabara.core.model.PhotoGeometry

/** Safely decodes a compact preview for learner-owned gallery or camera photos. */
@Composable
fun LocalPhoto(uri: String, modifier: Modifier = Modifier, targetRegion: TargetRegion? = null, maxEdge: Int = 1024) {
    val context = LocalContext.current
    val bitmap = produceState<Bitmap?>(null, uri, maxEdge) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                LocalImageDecoder.decode(context, uri.toUri(), maxEdge)
            }.getOrNull()
        }
    }.value
    if (bitmap == null) {
        Box(modifier.background(Color(0xFFF1F3F7)), contentAlignment = Alignment.Center) {
            Text("사진")
        }
    } else {
        Box(modifier) {
            Image(bitmap.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            targetRegion?.let { region ->
                Canvas(Modifier.fillMaxSize()) {
                    val fitted = PhotoGeometry.fittedTarget(region, bitmap.width, bitmap.height,
                        size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                    drawRect(
                        color = Color(0xFFE51C46),
                        topLeft = Offset((fitted.left * size.width).toFloat(), (fitted.top * size.height).toFloat()),
                        size = Size(((fitted.right - fitted.left) * size.width).toFloat(), ((fitted.bottom - fitted.top) * size.height).toFloat()),
                        style = Stroke(width = 3.dp.toPx()),
                    )
                }
            }
        }
    }
}
