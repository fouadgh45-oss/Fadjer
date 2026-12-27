package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ambient nocturnal Islamic background featuring a deep vertical gradient and
 * whisper-subtle eight-pointed geometric stars drawn on Canvas.
 */
@Composable
fun IslamicNocturnalBackground(
    darkMode: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bgTop = if (darkMode) Color(0xFF0A1427) else Color(0xFFFBF7EF)
    val bgBottom = if (darkMode) Color(0xFF05080F) else Color(0xFFEEE6D8)
    val starColor = MaterialTheme.colorScheme.primary.copy(alpha = if (darkMode) 0.05f else 0.07f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 110.dp.toPx()
            val radius = 20.dp.toPx()
            var y = step * 0.5f
            while (y < size.height + step) {
                var x = step * 0.5f
                while (x < size.width + step) {
                    val path = Path()
                    val points = 8
                    for (i in 0 until points * 2) {
                        val r = if (i % 2 == 0) radius else radius * 0.45f
                        val angle = (i * PI / points).toFloat()
                        val px = x + r * cos(angle)
                        val py = y + r * sin(angle)
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                    drawPath(path, color = starColor, style = Stroke(width = 1.dp.toPx()))
                    x += step
                }
                y += step
            }
        }
        content()
    }
}

/** Graceful golden circular dawn progress ring around the countdown. */
@Composable
fun FajrProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 206.dp,
    strokeWidth: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val goldStart = MaterialTheme.colorScheme.primary
    val goldEnd = MaterialTheme.colorScheme.tertiary
    val clamped = progress.coerceIn(0.02f, 1f)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(goldStart, goldEnd, goldStart)),
                startAngle = -90f,
                sweepAngle = clamped * 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        content()
    }
}

@Composable
fun GoldOrnamentDivider(modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    val dotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(lineColor)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Canvas(modifier = Modifier.size(10.dp)) {
            val path = Path().apply {
                moveTo(center.x, 0f)
                lineTo(this@Canvas.size.width, center.y)
                lineTo(center.x, this@Canvas.size.height)
                lineTo(0f, center.y)
                close()
            }
            drawPath(path, color = dotColor)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(lineColor)
        )
    }
}

@Composable
fun SubtleGlowOrb(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = size.minDimension / 2f
            )
        )
    }
}
