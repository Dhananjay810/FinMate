package com.example.finmate.ui.screens.insights

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.finmate.ui.screens.home.buildWeeklyData
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finmate.ui.components.*
import com.example.finmate.ui.theme.*
import com.example.finmate.utils.CurrencyUtils
import com.example.finmate.viewmodel.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(viewModel: TransactionViewModel) {
    val categoryBreakdown by viewModel.categoryBreakdown.collectAsStateWithLifecycle()
    val totalExpense by viewModel.totalExpense.collectAsStateWithLifecycle()
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme

    val savingsRate = if (totalIncome > 0)
        ((totalIncome - totalExpense) / totalIncome * 100).toInt().coerceIn(-100, 100)
    else 0

    val topCategory = categoryBreakdown.maxByOrNull { it.value }

    val donutSlices = categoryBreakdown.entries
        .sortedByDescending { it.value }
        .take(6)
        .mapIndexed { i, e -> DonutSlice(e.key, e.value, ChartColors[i % ChartColors.size]) }

    val weeklyData = remember(transactions) { buildWeeklyData(transactions) }
    val nudges = buildNudges(categoryBreakdown, savingsRate, totalExpense, totalIncome)

    Scaffold(
        containerColor = scheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Insights", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = scheme.onBackground)
                        Text("Understand your money", fontSize = 12.sp, color = scheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = scheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item { SavingsRateHeroCard(savingsRate, totalIncome, totalExpense) }

            if (donutSlices.isNotEmpty()) {
                item { InsightDonutCard(donutSlices, totalExpense) }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = scheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Weekly Spending Pattern", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = scheme.onSurface)
                        Text("blue bar = today", fontSize = 12.sp, color = scheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(16.dp))
                        WeeklyBarChart(weeklyData = weeklyData, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            if (topCategory != null) {
                item { TopCategoryCard(topCategory.key, topCategory.value, totalExpense) }
            }

            if (categoryBreakdown.isNotEmpty()) {
                item { CategoryBreakdownCard(categoryBreakdown, totalExpense) }
            }

            if (nudges.isNotEmpty()) {
                item {
                    Text("💬 Smart Nudges", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = scheme.onBackground)
                }
                nudges.forEach { nudge ->
                    item { NudgeCard(nudge) }
                }
            }

            if (categoryBreakdown.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📊", fontSize = 64.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No data yet", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = scheme.onSurface)
                            Text("Add transactions to unlock insights", fontSize = 13.sp, color = scheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavingsRateHeroCard(rate: Int, income: Double, expense: Double) {
    val isPositive = rate >= 0
    val gradient = if (isPositive)
        listOf(Color(0xFF00C853), Color(0xFF009624))
    else
        listOf(Color(0xFFE53935), Color(0xFFB71C1C))

    Box(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(brush = Brush.linearGradient(colors = gradient))
            .padding(20.dp)
    ) {
        Column {
            Text("Monthly Savings Rate", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "${if (isPositive) "+" else ""}$rate%",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 48.sp,
                    letterSpacing = (-2).sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isPositive) "saving ✅" else "overspending ⚠️",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatPill("Income", CurrencyUtils.formatShort(income), Modifier.weight(1f))
                StatPill("Expense", CurrencyUtils.formatShort(expense), Modifier.weight(1f))
                StatPill("Saved", CurrencyUtils.formatShort((income - expense).coerceAtLeast(0.0)), Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.15f)).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
    }
}

@Composable
fun InsightDonutCard(slices: List<DonutSlice>, totalExpense: Double) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Expense Distribution", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = scheme.onSurface)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                DonutChart(
                    slices = slices,
                    centerText = CurrencyUtils.formatShort(totalExpense),
                    centerSubText = "total",
                    modifier = Modifier.size(150.dp),
                    strokeWidth = 24.dp
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    slices.forEach { slice ->
                        val pct = (slice.value / slices.sumOf { it.value } * 100).toInt()
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(slice.color))
                            Text(slice.label, fontSize = 12.sp, color = scheme.onSurface, modifier = Modifier.weight(1f))
                            Text("$pct%", fontSize = 12.sp, color = scheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopCategoryCard(category: String, amount: Double, totalExpense: Double) {
    val scheme = MaterialTheme.colorScheme
    val pct = if (totalExpense > 0) (amount / totalExpense * 100).toInt() else 0
    val animPct by animateFloatAsState(
        targetValue = pct / 100f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "top"
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("🏆 Top Spending Category", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = scheme.onSurface)
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp))
                        .background(ErrorRed.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) { Text(getCategoryEmoji(category), fontSize = 28.sp) }
                Column(modifier = Modifier.weight(1f)) {
                    Text(category, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = scheme.onSurface)
                    Text("${CurrencyUtils.format(amount)} ($pct% of total)", color = ErrorRed, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(6.dp)
                            .clip(RoundedCornerShape(3.dp)).background(ErrorRed.copy(alpha = 0.12f))
                    ) {
                        Box(modifier = Modifier.fillMaxWidth(animPct).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(ErrorRed))
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryBreakdownCard(breakdown: Map<String, Double>, totalExpense: Double) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("All Categories", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = scheme.onSurface)
            breakdown.entries.sortedByDescending { it.value }.forEach { (cat, amount) ->
                val pct = if (totalExpense > 0) (amount / totalExpense * 100).toInt() else 0
                val animPct by animateFloatAsState(targetValue = pct / 100f, animationSpec = tween(800), label = cat)
                val color = getCategoryColor(cat)
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(getCategoryEmoji(cat), fontSize = 18.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cat, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = scheme.onSurface)
                            Text("${CurrencyUtils.format(amount)} · $pct%", fontSize = 12.sp, color = scheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(5.dp)
                                .clip(RoundedCornerShape(3.dp)).background(color.copy(alpha = 0.15f))
                        ) {
                            Box(modifier = Modifier.fillMaxWidth(animPct).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(color))
                        }
                    }
                }
            }
        }
    }
}

data class Nudge(val emoji: String, val title: String, val message: String, val color: Color)

@Composable
fun NudgeCard(nudge: Nudge) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = nudge.color.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(nudge.emoji, fontSize = 24.sp)
            Column {
                Text(nudge.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = nudge.color)
                Spacer(modifier = Modifier.height(2.dp))
                Text(nudge.message, fontSize = 12.sp, color = scheme.onSurfaceVariant, lineHeight = 17.sp)
            }
        }
    }
}

fun buildNudges(breakdown: Map<String, Double>, savingsRate: Int, totalExpense: Double, totalIncome: Double): List<Nudge> {
    val nudges = mutableListOf<Nudge>()
    if (savingsRate < 0) {
        nudges.add(Nudge("🚨", "Overspending Alert!", "You're spending more than you earn. Review your expenses immediately and cut non-essentials.", ErrorRed))
    } else if (savingsRate < 10) {
        nudges.add(Nudge("⚠️", "Low Savings Warning", "You're only saving $savingsRate% of income. Financial experts recommend saving at least 20%.", WarningAmber))
    } else if (savingsRate >= 30) {
        nudges.add(Nudge("🏆", "Savings Champion!", "Amazing! You're saving $savingsRate% of your income. Consider investing the surplus for growth.", PrimaryGreen))
    }
    val foodSpend = breakdown["Food"] ?: 0.0
    if (totalExpense > 0 && foodSpend / totalExpense > 0.35)
        nudges.add(Nudge("🍔", "High Food Spending", "Food is ${(foodSpend / totalExpense * 100).toInt()}% of your expenses. Try meal prepping to cut costs by up to 40%.", FoodColor))
    val entSpend = breakdown["Entertainment"] ?: 0.0
    if (totalExpense > 0 && entSpend / totalExpense > 0.15)
        nudges.add(Nudge("🎬", "Entertainment Check", "You're spending ${(entSpend / totalExpense * 100).toInt()}% on entertainment. Set a monthly entertainment budget.", EntertainmentColor))
    val shopSpend = breakdown["Shopping"] ?: 0.0
    if (totalExpense > 0 && shopSpend / totalExpense > 0.25)
        nudges.add(Nudge("🛍", "Shopping Alert", "Shopping is ${(shopSpend / totalExpense * 100).toInt()}% of expenses. Try the 24-hour rule before buying.", ShoppingColor))
    if (nudges.isEmpty() && totalExpense > 0)
        nudges.add(Nudge("✅", "Looking Good!", "Your spending looks balanced. Keep tracking daily to maintain this healthy habit.", AccentBlue))
    return nudges
}

fun getCategoryEmoji(category: String): String {
    return when (category.lowercase()) {
        "food", "dining"    -> "🍔"
        "transport"         -> "🚗"
        "shopping"          -> "🛍"
        "entertainment"     -> "🎬"
        "health"            -> "💊"
        "utilities","bills" -> "⚡"
        "salary"            -> "💼"
        "freelance"         -> "💻"
        "business"          -> "🏢"
        "investment"        -> "📈"
        "gift"              -> "🎁"
        "education"         -> "📚"
        "rental"            -> "🏠"
        "bonus"             -> "🎉"
        else                -> "💳"
    }
}

fun getCategoryColor(category: String): Color {
    return when (category.lowercase()) {
        "food", "dining"              -> FoodColor
        "transport"                   -> TransportColor
        "shopping"                    -> ShoppingColor
        "entertainment"               -> EntertainmentColor
        "health"                      -> HealthColor
        "utilities", "bills"          -> UtilitiesColor
        "salary","freelance","business"-> SalaryColor
        else                          -> OtherColor
    }
}