package com.usbarsenal.app.lcd

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// How strongly a shade covers what is under it: D25 for a hint, D50 for "not available now"
enum class Dither(internal val alpha: Float) {
    D25(0.25f),
    D50(0.6f),
}

// A part that cannot be used: the ground laid over it at the level's strength, as Material's disabled look
fun Modifier.dither(level: Dither, colors: LcdColors) = drawWithCache {
    onDrawBehind { drawRect(colors.ground.copy(alpha = level.alpha)) }
}

// An empty slot: its content shown at Material's 38% disabled opacity
fun Modifier.ghost(ground: Color) = drawWithCache {
    onDrawWithContent {
        drawContent()
        drawRect(ground.copy(alpha = 0.62f))
    }
}

// The keyboard focus ring: 2dp, rounded, 3dp clear of the element
fun Modifier.focusOutline(ink: Color) = drawWithCache {
    val width = 2.dp.toPx()
    val inset = 3.dp.toPx() + width / 2
    onDrawWithContent {
        drawContent()
        drawRoundRect(
            ink,
            topLeft = Offset(-inset, -inset),
            size = Size(size.width + 2 * inset, size.height + 2 * inset),
            cornerRadius = CornerRadius(12.dp.toPx()),
            style = Stroke(width),
        )
    }
}

// A dashed rounded outline whose inner edge is [outset] outside the element; a negative one draws inside it
fun Modifier.dashedRect(ink: Color, outset: Dp) = drawWithCache {
    val width = 1.dp.toPx()
    val inset = outset.toPx() + width / 2
    val stroke = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4 * width, 4 * width)))
    onDrawWithContent {
        drawContent()
        drawRoundRect(
            ink.copy(alpha = 0.6f),
            topLeft = Offset(-inset, -inset),
            size = Size(size.width + 2 * inset, size.height + 2 * inset),
            cornerRadius = CornerRadius(12.dp.toPx()),
            style = stroke,
        )
    }
}

// .wire's dashes, 4dp on and 4dp off, along the long side of the element and as thick as its short one
fun Modifier.dashes(ink: Color) = drawWithCache {
    val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
    val across = size.width > size.height
    val end = if (across) Offset(size.width, size.height / 2) else Offset(size.width / 2, size.height)
    val start = if (across) Offset(0f, size.height / 2) else Offset(size.width / 2, 0f)
    onDrawBehind { drawLine(ink, start, end, if (across) size.height else size.width, pathEffect = dash) }
}
