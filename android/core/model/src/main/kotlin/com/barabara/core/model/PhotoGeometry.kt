package com.barabara.core.model

data class PixelRect(val x: Double, val y: Double, val width: Double, val height: Double) {
    init {
        require(listOf(x, y, width, height).all { it.isFinite() })
        require(x >= 0 && y >= 0 && width > 0 && height > 0)
    }
}

/** Coordinate rules shared by photo rendering, cropping and OCR overlays. */
object PhotoGeometry {
    fun focusView(target: PixelRect, sourceWidth: Int, sourceHeight: Int, padding: Double = .2): PixelRect {
        require(sourceWidth > 0 && sourceHeight > 0 && padding in 0.0..1.0)
        require(target.x + target.width <= sourceWidth && target.y + target.height <= sourceHeight)
        val left = (target.x - target.width * padding).coerceAtLeast(0.0)
        val top = (target.y - target.height * padding).coerceAtLeast(0.0)
        val right = (target.x + target.width * (1 + padding)).coerceAtMost(sourceWidth.toDouble())
        val bottom = (target.y + target.height * (1 + padding)).coerceAtMost(sourceHeight.toDouble())
        return PixelRect(left, top, right - left, bottom - top)
    }

    fun rescale(rect: PixelRect, sourceWidth: Int, sourceHeight: Int, width: Int, height: Int): PixelRect {
        require(sourceWidth > 0 && sourceHeight > 0 && width > 0 && height > 0)
        require(rect.x + rect.width <= sourceWidth + .001 && rect.y + rect.height <= sourceHeight + .001)
        val sx = width.toDouble() / sourceWidth
        val sy = height.toDouble() / sourceHeight
        return PixelRect(rect.x * sx, rect.y * sy, rect.width * sx, rect.height * sy)
    }

    fun relativeToView(target: PixelRect, view: PixelRect): TargetRegion = TargetRegion(
        ((target.x - view.x) / view.width).coerceIn(0.0, 1.0),
        ((target.y - view.y) / view.height).coerceIn(0.0, 1.0),
        ((target.x + target.width - view.x) / view.width).coerceIn(0.0, 1.0),
        ((target.y + target.height - view.y) / view.height).coerceIn(0.0, 1.0),
    )

    fun fittedTarget(target: TargetRegion, imageWidth: Int, imageHeight: Int, viewWidth: Int, viewHeight: Int): TargetRegion {
        require(imageWidth > 0 && imageHeight > 0 && viewWidth > 0 && viewHeight > 0)
        val scale = minOf(viewWidth.toDouble() / imageWidth, viewHeight.toDouble() / imageHeight)
        val width = imageWidth * scale
        val height = imageHeight * scale
        val x = (viewWidth - width) / 2
        val y = (viewHeight - height) / 2
        return TargetRegion((x + target.left * width) / viewWidth, (y + target.top * height) / viewHeight,
            (x + target.right * width) / viewWidth, (y + target.bottom * height) / viewHeight)
    }

    fun cropRegion(horizontal: Double, vertical: Double, zoom: Double): TargetRegion {
        require(horizontal in -1.0..1.0 && vertical in -1.0..1.0 && zoom in 1.0..2.5)
        val extent = 1 / zoom
        val left = (horizontal + 1) / 2 * (1 - extent)
        val top = (vertical + 1) / 2 * (1 - extent)
        return TargetRegion(left, top, (left + extent).coerceAtMost(1.0), (top + extent).coerceAtMost(1.0))
    }
}
