package com.barabara.phase1

import com.barabara.core.model.*

fun photoGeometryTests(): List<Pair<String, () -> Unit>> = listOf(
    "word_zoom_keeps_the_whole_word_and_clamps_at_photo_edges" to {
        val view = PhotoGeometry.focusView(PixelRect(900.0, 400.0, 100.0, 100.0), 1000, 500, .2)
        check(view == PixelRect(880.0, 380.0, 120.0, 120.0))
        check(PhotoGeometry.focusView(PixelRect(0.0, 0.0, 50.0, 100.0), 1000, 500, .2) == PixelRect(0.0, 0.0, 60.0, 120.0))
    },
    "logical_photo_coordinates_scale_to_resized_asset" to {
        val view = PixelRect(100.0, 200.0, 600.0, 800.0)
        val mapped = PhotoGeometry.rescale(view, 1200, 1600, 600, 800)
        check(mapped == PixelRect(50.0, 100.0, 300.0, 400.0))
        val target = PhotoGeometry.relativeToView(PixelRect(160.0, 280.0, 120.0, 160.0), view)
        check(kotlin.math.abs(target.left - .1) < .00001)
        check(kotlin.math.abs(target.bottom - .3) < .00001)
    },
    "letterboxed_photo_target_excludes_padding" to {
        val region = PhotoGeometry.fittedTarget(TargetRegion(.1, .2, .8, .6), 1000, 500, 300, 300)
        check(kotlin.math.abs(region.top - .35) < .00001)
        check(kotlin.math.abs(region.bottom - .55) < .00001)
    },
    "crop_focus_and_zoom_are_bounded" to {
        check(PhotoGeometry.cropRegion(1.0, -1.0, 2.0) == TargetRegion(.5, 0.0, 1.0, .5))
        check(PhotoGeometry.cropRegion(0.0, 0.0, 1.0) == TargetRegion(0.0, 0.0, 1.0, 1.0))
        check(runCatching { PhotoGeometry.cropRegion(0.0, 0.0, Double.NaN) }.isFailure)
    },
)
