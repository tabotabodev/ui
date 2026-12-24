package com.tabotabo.ui.button

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Stroke width of drawn icons, as a fraction of their size. */
private const val ICON_STROKE_FRACTION = 0.12f

/** Side of the grid that [strokeOnGrid] points are given on. */
private const val ICON_GRID = 24f

/**
 * A back arrow drawn as simple vector strokes in `LocalContentColor`, centred by its drawn
 * bounds rather than font metrics. Decorative: the enclosing [IconAction] carries the label.
 */
@Composable
internal fun BackArrowIcon(modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier = modifier.size(24.dp)) {
        val stroke = size.minDimension * ICON_STROKE_FRACTION
        val midY = size.height / 2
        val tip = Offset(stroke / 2, midY)
        val head = size.width * 0.45f
        drawLine(color, tip, Offset(size.width - stroke / 2, midY), stroke, StrokeCap.Round)
        drawLine(color, tip, Offset(head, midY - head + stroke / 2), stroke, StrokeCap.Round)
        drawLine(color, tip, Offset(head, midY + head - stroke / 2), stroke, StrokeCap.Round)
    }
}

/** A tick drawn as simple vector strokes in `LocalContentColor`. Decorative: the option it marks carries the state. */
@Composable
internal fun CheckIcon(modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier = modifier.size(24.dp)) {
        val stroke = size.minDimension * ICON_STROKE_FRACTION
        val corner = Offset(size.width * 0.4f, size.height * 0.78f)
        drawLine(color, Offset(size.width * 0.12f, size.height * 0.52f), corner, stroke, StrokeCap.Round)
        drawLine(color, corner, Offset(size.width * 0.88f, size.height * 0.24f), stroke, StrokeCap.Round)
    }
}

/** A pencil drawn as thin strokes in `LocalContentColor`. Decorative: the enclosing button carries the label. */
@Composable
internal fun EditIcon(modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier = modifier.size(24.dp)) {
        strokeOnGrid(color, listOf(Offset(4f, 20f), Offset(5f, 15.5f), Offset(16f, 4.5f), Offset(19.5f, 8f), Offset(8.5f, 19f)), closed = true)
        strokeOnGrid(color, listOf(Offset(13f, 7.5f), Offset(16.5f, 11f)))
    }
}

/** Two crossing arrows drawn as thin strokes in `LocalContentColor`. Decorative: the enclosing button carries the label. */
@Composable
internal fun ShuffleIcon(modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier = modifier.size(24.dp)) {
        strokeOnGrid(color, listOf(Offset(4f, 20f), Offset(20f, 4f)))
        strokeOnGrid(color, listOf(Offset(15f, 4f), Offset(20f, 4f), Offset(20f, 9f)))
        strokeOnGrid(color, listOf(Offset(4f, 4f), Offset(9f, 9f)))
        strokeOnGrid(color, listOf(Offset(15f, 15f), Offset(20f, 20f)))
        strokeOnGrid(color, listOf(Offset(15f, 20f), Offset(20f, 20f), Offset(20f, 15f)))
    }
}

/**
 * A power symbol, a ring open at the top with a line through the gap, drawn as thin strokes in
 * `LocalContentColor`. Decorative: the enclosing control carries the label and state.
 */
@Composable
internal fun PowerIcon(modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier = modifier.size(24.dp)) {
        val scale = size.minDimension / ICON_GRID
        drawArc(
            color = color,
            startAngle = -45f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(5f, 6f) * scale,
            size = Size(14f, 14f) * scale,
            style = gridStroke(scale),
        )
        strokeOnGrid(color, listOf(Offset(12f, 4f), Offset(12f, 12f)))
    }
}

/** The thin, rounded stroke of icons drawn on the [ICON_GRID], for a grid scaled by [scale]. */
private fun gridStroke(scale: Float) = Stroke(width = 2 * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)

/** Strokes a line through [points], given on a 24 × 24 grid that is scaled to the canvas. */
private fun DrawScope.strokeOnGrid(color: Color, points: List<Offset>, closed: Boolean = false) {
    val scale = size.minDimension / ICON_GRID
    val path = Path().apply {
        moveTo(points.first().x * scale, points.first().y * scale)
        points.drop(1).forEach { lineTo(it.x * scale, it.y * scale) }
        if (closed) close()
    }
    drawPath(path, color, style = gridStroke(scale))
}
