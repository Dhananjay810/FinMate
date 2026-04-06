package com.example.finmate.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finmate.ui.theme.AccentBlue
import com.example.finmate.ui.theme.PrimaryGreen

@Composable
fun WeeklyBarChart(
    weeklyData: Map<String, Double>,
    modifier: Modifier = Modifier,
    barColor: Color = PrimaryGreen,
    highlightColor: Color = AccentBlue
) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val values = days.map { weeklyData[it] ?: 0.0 }
    val maxValue = values.maxOrNull()?.takeIf { it > 0 } ?: 1.0

    // Use theme colors for labels
    val scheme = MaterialTheme.colorScheme

    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(weeklyData) {
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
    }

    // Today's index (Mon=0 ... Sun=6)
    val todayIndex = java.util.Calendar.getInstance()
        .get(java.util.Calendar.DAY_OF_WEEK)
        .let { (it - 2 + 7) % 7 }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            values.forEachIndexed { index, value ->
                val isToday = index == todayIndex
                val heightFraction = ((value / maxValue) * animProgress.value)
                    .toFloat().coerceIn(0.05f, 1f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.width(32.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(20.dp)
                            .fillMaxHeight(heightFraction)
                    ) {
                        drawRoundRect(
                            color = if (isToday) highlightColor else barColor,
                            size = Size(size.width, size.height),
                            cornerRadius = CornerRadius(8.dp.toPx())
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Day labels use theme color
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            days.forEachIndexed { index, day ->
                Text(
                    day,
                    fontSize = 11.sp,
                    fontWeight = if (index == todayIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (index == todayIndex) AccentBlue else scheme.onSurfaceVariant
                )
            }
        }
    }
}