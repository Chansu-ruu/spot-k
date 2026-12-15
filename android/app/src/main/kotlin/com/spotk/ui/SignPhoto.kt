package com.spotk.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.barabara.core.model.SignId
import com.spotk.platform.PhotoFrame
import com.spotk.platform.SignPhotoCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SignPhoto(
    catalog: SignPhotoCatalog,
    signId: SignId,
    modifier: Modifier = Modifier,
    showTargetOutline: Boolean = true,
    expandable: Boolean = true,
) {
    var focus by remember(signId) { mutableStateOf(true) }
    var expanded by remember(signId) { mutableStateOf(false) }
    val frame by produceState<PhotoFrame?>(null, signId, expanded, focus) {
        value = withContext(Dispatchers.IO) { runCatching { catalog.load(signId, expanded, focus = expanded && focus) }.getOrNull() }
    }
    val current = frame
    if (current == null) {
        if (expanded) Dialog(onDismissRequest = { expanded = false }) {
            androidx.compose.material3.Surface {
                Column(Modifier.padding(18.dp)) {
                    Text(ui("Photo unavailable", "写真を表示できません"))
                    Button(onClick = { expanded = false }) { Text(ui("Close", "閉じる")) }
                }
            }
        } else Box(Modifier.fillMaxWidth().aspectRatio(1f)) { Text(ui("Photo unavailable", "写真を表示できません")) }
        return
    }
    if (expanded) {
        Dialog(onDismissRequest = { expanded = false }) {
            androidx.compose.material3.Surface(shape = MaterialTheme.shapes.large) {
                Column(Modifier.padding(12.dp).verticalScroll(rememberScrollState())) {
                    Row {
                        OutlinedButton(onClick = { focus = true }, enabled = !focus) { Text(ui("Word", "文字を拡大")) }
                        OutlinedButton(onClick = { focus = false }, enabled = focus) { Text(ui("Full photo", "写真全体")) }
                    }
                    Box(Modifier.heightIn(max = 420.dp)) {
                        PhotoWithOutline(current, showTargetOutline = true, onClick = null)
                    }
                    Text(current.credit, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 8.dp))
                    Button(onClick = { expanded = false }) { Text(ui("Close", "閉じる")) }
                }
            }
        }
    } else {
        Box(modifier.clipToBounds(), contentAlignment = Alignment.Center) {
            if (!expandable && !showTargetOutline) {
                Image(current.bitmap.asImageBitmap(), contentDescription = null,
                    modifier = Modifier.matchParentSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    alignment = Alignment.TopCenter)
            } else PhotoWithOutline(current, showTargetOutline = showTargetOutline, onClick = if (expandable) ({ expanded = true }) else null)
        }
    }
}

@Composable
private fun PhotoWithOutline(frame: PhotoFrame, showTargetOutline: Boolean, onClick: (() -> Unit)?) {
    Box(
        Modifier.aspectRatio(frame.bitmap.width.toFloat() / frame.bitmap.height)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics { contentDescription = "Enlarge sign photo" },
    ) {
        Image(frame.bitmap.asImageBitmap(), contentDescription = null, modifier = Modifier.matchParentSize(), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
        if (showTargetOutline) {
            Canvas(Modifier.matchParentSize()) {
                val target = com.barabara.core.model.PhotoGeometry.fittedTarget(
                    com.barabara.core.model.TargetRegion(frame.targetLeft.toDouble(), frame.targetTop.toDouble(),
                        frame.targetRight.toDouble(), frame.targetBottom.toDouble()), frame.bitmap.width, frame.bitmap.height,
                    size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                drawRect(
                    color = Color(0xFFE51C46),
                    topLeft = Offset((target.left * size.width).toFloat(), (target.top * size.height).toFloat()),
                    size = Size(((target.right - target.left) * size.width).toFloat(), ((target.bottom - target.top) * size.height).toFloat()),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }
    }
}
