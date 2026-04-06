package com.example.finmate.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finmate.data.local.entity.GoalEntity
import com.example.finmate.data.local.entity.TransactionEntity
import com.example.finmate.ui.components.DonutChart
import com.example.finmate.ui.components.DonutSlice
import com.example.finmate.ui.components.WeeklyBarChart
import com.example.finmate.ui.theme.*
import com.example.finmate.utils.CurrencyUtils
import java.util.*

fun buildWeeklyData(transactions: List<TransactionEntity>): Map<String, Double> {
    val calendar = Calendar.getInstance()
    val now = System.currentTimeMillis()
    // Reset calendar to start of current week (Monday)
    calendar.timeInMillis = now
    calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val startOfWeek = calendar.timeInMillis

    val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val result = mutableMapOf("Mon" to 0.0, "Tue" to 0.0, "Wed" to 0.0, "Thu" to 0.0, "Fri" to 0.0, "Sat" to 0.0, "Sun" to 0.0)

    // Calculate only expenses for the current week
    transactions.filter { it.date >= startOfWeek && it.type == "EXPENSE" }.forEach {
        calendar.timeInMillis = it.date
        val dayIndex = calendar.get(Calendar.DAY_OF_WEEK) - 1
        val dayName = dayNames[dayIndex]
        result[dayName] = (result[dayName] ?: 0.0) + it.amount
    }
    return result
}

@Composable
fun SpendingChartCard(slices: List<DonutSlice>, totalExpense: Double, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Top Spending",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = scheme.onSurface // Corrected color
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                DonutChart(
                    slices = slices,
                    centerText = CurrencyUtils.formatShort(totalExpense),
                    centerSubText = "total",
                    modifier = Modifier.size(120.dp)
                )
                Spacer(modifier = Modifier.width(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    slices.take(4).forEach { slice ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(slice.color))
                            Text(
                                slice.label,
                                fontSize = 13.sp,
                                color = scheme.onSurfaceVariant // Corrected color for legend
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyChartCard(weeklyData: Map<String, Double>, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Weekly Spending",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = scheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            // Ensure chart has enough height to draw bars
            WeeklyBarChart(
                weeklyData = weeklyData,
                modifier = Modifier.fillMaxWidth().height(140.dp)
            )
        }
    }
}

@Composable
fun GoalPreviewCard(goal: GoalEntity, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val progress = (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(AccentBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = AccentBlue)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = scheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = AccentBlue,
                    trackColor = AccentBlue.copy(alpha = 0.1f)
                )
            }
            Text(
                "${(progress * 100).toInt()}%",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = AccentBlue
            )
        }
    }
}

@Composable
fun DailyTipCard(tip: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AccentPurple.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(24.dp))
            Text(
                tip,
                fontSize = 13.sp,
                color = scheme.onSurface, // Corrected from scheme.surface
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun EmptyTransactionsCard(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📭", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "No transactions yet",
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = scheme.onSurfaceVariant
            )
        }
    }
}