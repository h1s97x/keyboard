package com.zenkit.keyboard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 自绘矢量图标（Canvas），避免依赖图标字体资源。 */

@Composable
fun ShiftGlyph(
    color: Color,
    filled: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.14f)
            lineTo(w * 0.88f, h * 0.54f)
            lineTo(w * 0.64f, h * 0.54f)
            lineTo(w * 0.64f, h * 0.86f)
            lineTo(w * 0.36f, h * 0.86f)
            lineTo(w * 0.36f, h * 0.54f)
            lineTo(w * 0.12f, h * 0.54f)
            close()
        }
        if (filled) {
            drawPath(path, color = color)
        } else {
            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = w * 0.075f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}

@Composable
fun BackspaceGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val outline = Path().apply {
            moveTo(w * 0.38f, h * 0.24f)
            lineTo(w * 0.88f, h * 0.24f)
            lineTo(w * 0.88f, h * 0.76f)
            lineTo(w * 0.38f, h * 0.76f)
            lineTo(w * 0.10f, h * 0.5f)
            close()
        }
        drawPath(outline, color = color, style = stroke)
        drawLine(color, Offset(w * 0.50f, h * 0.38f), Offset(w * 0.72f, h * 0.62f), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.72f, h * 0.38f), Offset(w * 0.50f, h * 0.62f), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
    }
}

@Composable
fun EnterGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.085f
        val path = Path().apply {
            moveTo(w * 0.82f, h * 0.24f)
            lineTo(w * 0.82f, h * 0.58f)
            lineTo(w * 0.26f, h * 0.58f)
        }
        drawPath(path, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val arrow = Path().apply {
            moveTo(w * 0.40f, h * 0.40f)
            lineTo(w * 0.22f, h * 0.58f)
            lineTo(w * 0.40f, h * 0.76f)
        }
        drawPath(arrow, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun SettingsGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)
        drawCircle(color = color, radius = w * 0.17f, center = center, style = Stroke(width = w * 0.08f))
        drawCircle(color = color, radius = w * 0.055f, center = center)
        val teeth = 8
        val inner = w * 0.27f
        val outer = w * 0.40f
        for (i in 0 until teeth) {
            val angle = Math.toRadians(i * 360.0 / teeth)
            val dx = kotlin.math.cos(angle).toFloat()
            val dy = kotlin.math.sin(angle).toFloat()
            drawLine(
                color = color,
                start = Offset(center.x + dx * inner, center.y + dy * inner),
                end = Offset(center.x + dx * outer, center.y + dy * outer),
                strokeWidth = w * 0.09f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun EmojiGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(color = color, radius = w * 0.40f, center = Offset(w / 2f, h / 2f), style = Stroke(width = w * 0.075f))
        drawCircle(color = color, radius = w * 0.055f, center = Offset(w * 0.36f, h * 0.42f))
        drawCircle(color = color, radius = w * 0.055f, center = Offset(w * 0.64f, h * 0.42f))
        drawArc(
            color = color,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.27f, h * 0.30f),
            size = Size(w * 0.46f, h * 0.42f),
            style = Stroke(width = w * 0.075f, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun ClipboardGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val body = Path().apply {
            moveTo(w * 0.30f, h * 0.24f)
            lineTo(w * 0.18f, h * 0.24f)
            lineTo(w * 0.18f, h * 0.88f)
            lineTo(w * 0.82f, h * 0.88f)
            lineTo(w * 0.82f, h * 0.24f)
            lineTo(w * 0.70f, h * 0.24f)
        }
        drawPath(body, color = color, style = stroke)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.34f, h * 0.10f),
            size = Size(w * 0.32f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )
        drawLine(color, Offset(w * 0.32f, h * 0.46f), Offset(w * 0.68f, h * 0.46f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.32f, h * 0.62f), Offset(w * 0.68f, h * 0.62f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.32f, h * 0.78f), Offset(w * 0.56f, h * 0.78f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    }
}

@Composable
fun BackGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.085f
        drawLine(color, Offset(w * 0.22f, h * 0.5f), Offset(w * 0.80f, h * 0.5f), strokeWidth = sw, cap = StrokeCap.Round)
        val head = Path().apply {
            moveTo(w * 0.42f, h * 0.30f)
            lineTo(w * 0.20f, h * 0.50f)
            lineTo(w * 0.42f, h * 0.70f)
        }
        drawPath(head, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
