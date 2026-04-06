package com.example.finmate.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class DonutSlice(
    val label: String,
    val value: Double,
    val color: Color
)

@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    centerText: String,
    centerSubText: String,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 28.dp
) {
    // Animate drawing of chart on first load
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(slices) {
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
    }

    val total = slices.sumOf { it.value }.toFloat()
    if (total == 0f) return

    // Use theme colors so text adapts to dark/light
    val scheme = MaterialTheme.colorScheme

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            val diameter = minOf(size.width, size.height) - strokeWidth.toPx()
            val topLeft = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )
            val arcSize = Size(diameter, diameter)
            var startAngle = -90f

            slices.forEach { slice ->
                val sweepAngle = (slice.value / total).toFloat() * 360f * animProgress.value
                drawArc(
                    color = slice.color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke
                )
                startAngle += sweepAngle + 2f
            }
        }

        // Center text uses theme colors
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                centerText,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = scheme.onSurface
            )
            Text(
                centerSubText,
                fontSize = 11.sp,
                color = scheme.onSurfaceVariant
            )
        }
    }
}