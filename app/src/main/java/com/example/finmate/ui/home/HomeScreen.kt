package com.example.finmate.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finmate.data.local.entity.GoalEntity
import com.example.finmate.data.local.entity.TransactionEntity
import com.example.finmate.ui.components.DonutChart
import com.example.finmate.ui.components.DonutSlice
import com.example.finmate.ui.components.TransactionItem
import com.example.finmate.ui.components.WeeklyBarChart
import com.example.finmate.ui.theme.AccentBlue
import com.example.finmate.ui.theme.AccentPurple
import com.example.finmate.ui.theme.ChartColors
import com.example.finmate.ui.theme.ErrorRed
import com.example.finmate.ui.theme.PrimaryGreen
import com.example.finmate.ui.theme.WarningAmber
import com.example.finmate.utils.CurrencyUtils
import com.example.finmate.viewmodel.GoalViewModel
import com.example.finmate.viewmodel.TransactionViewModel
import java.util.Calendar

// ── Daily tips shown at bottom of home screen ─────────────────────
val DAILY_TIPS = listOf(
    "Pack lunch 3x this week — save up to ₹600!",
    "Walk short distances instead of auto — save ₹50/day",
    "Making coffee at home saves ₹3,000/month vs café",
    "Review your subscriptions — cancel unused ones today",
    "Make a shopping list before going to the store",
    "The 24-hour rule: Wait a day before any big purchase",
    "Transfer savings to a separate account immediately",
    "Unplug chargers when not in use — cuts electricity bill",
    "Cook in bulk on Sundays — saves money and time",
    "Check your spending every Sunday — awareness = control"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    transactionViewModel: TransactionViewModel,
    goalViewModel: GoalViewModel,
    onAddTransaction: () -> Unit
) {
    val balance by transactionViewModel.balance.collectAsStateWithLifecycle()
    val totalIncome by transactionViewModel.totalIncome.collectAsStateWithLifecycle()
    val totalExpense by transactionViewModel.totalExpense.collectAsStateWithLifecycle()
    val transactions by transactionViewModel.transactions.collectAsStateWithLifecycle()
    val activeGoals by goalViewModel.activeGoals.collectAsStateWithLifecycle()
    val categoryBreakdown by transactionViewModel.categoryBreakdown.collectAsStateWithLifecycle()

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
        val result = mutableMapOf(
            "Mon" to 0.0,
            "Tue" to 0.0,
            "Wed" to 0.0,
            "Thu" to 0.0,
            "Fri" to 0.0,
            "Sat" to 0.0,
            "Sun" to 0.0
        )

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
    fun SpendingChartCard(
        slices: List<DonutSlice>,
        totalExpense: Double,
        modifier: Modifier = Modifier
    ) {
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(slice.color))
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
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
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AccentBlue.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = AccentBlue)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        goal.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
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
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = AccentPurple,
                    modifier = Modifier.size(24.dp)
                )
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
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
    val scheme = MaterialTheme.colorScheme

    // Pick a tip based on day of year — changes daily
    val todayTip = remember {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        DAILY_TIPS[dayOfYear % DAILY_TIPS.size]
    }

    // Calculate savings score 0-100
    val savingsScore = remember(totalIncome, totalExpense) {
        if (totalIncome > 0)
            ((totalIncome - totalExpense) / totalIncome * 100).toInt().coerceIn(0, 100)
        else 0
    }

    // Build weekly spending data for bar chart
    val weeklyData = remember(transactions) {
        buildWeeklyData(transactions)
    }

    // Build donut chart slices from category breakdown
    val donutSlices = remember(categoryBreakdown) {
        categoryBreakdown.entries
            .sortedByDescending { it.value }
            .take(6)
            .mapIndexed { index, entry ->
                DonutSlice(entry.key, entry.value, ChartColors[index % ChartColors.size])
            }
    }

    // ── FAB hide on scroll down, show on scroll up ────────────────
    val listState = rememberLazyListState()
    var previousIndex by remember { mutableStateOf(0) }
    var previousOffset by remember { mutableStateOf(0) }
    var isFabVisible by remember { mutableStateOf(true) }

    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        val currentIndex = listState.firstVisibleItemIndex
        val currentOffset = listState.firstVisibleItemScrollOffset
        isFabVisible = when {
            currentIndex == 0 && currentOffset == 0 -> true
            currentIndex < previousIndex -> true
            currentIndex == previousIndex && currentOffset < previousOffset -> true
            else -> false
        }
        previousIndex = currentIndex
        previousOffset = currentOffset
    }

    Scaffold(
        containerColor = scheme.background,
        floatingActionButton = {
            AnimatedVisibility(
                visible = isFabVisible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                FloatingActionButton(
                    onClick = onAddTransaction,
                    containerColor = PrimaryGreen,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Transaction")
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            // Dark gradient header — looks great on both light and dark mode
            item { HeaderBalanceSection(balance, totalIncome, totalExpense) }

            // Savings health score bar
            item {
                Spacer(modifier = Modifier.height(16.dp))
                SavingsScoreCard(
                    score = savingsScore,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Donut spending chart
            if (donutSlices.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    SpendingChartCard(
                        slices = donutSlices,
                        totalExpense = totalExpense,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Weekly bar chart
            item {
                Spacer(modifier = Modifier.height(16.dp))
                WeeklyChartCard(
                    weeklyData = weeklyData,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Active goal preview
            if (activeGoals.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    GoalPreviewCard(
                        goal = activeGoals.first(),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Daily money tip
            item {
                Spacer(modifier = Modifier.height(16.dp))
                DailyTipCard(
                    tip = todayTip,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Recent transactions header
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Transactions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = scheme.onBackground
                    )
                    Text(
                        "${transactions.size} total",
                        fontSize = 12.sp,
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            // Empty state
            if (transactions.isEmpty()) {
                item {
                    EmptyTransactionsCard(
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Last 5 transactions
            items(transactions.take(5)) { transaction ->
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    TransactionItem(
                        transaction = transaction,
                        onClick = {}
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMPONENTS — each one below is defined ONCE only
// ─────────────────────────────────────────────────────────────────────────────

// ── Header — dark gradient works in both light and dark mode ──────
@Composable
fun HeaderBalanceSection(balance: Double, income: Double, expense: Double) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D1B2A), Color(0xFF1B2838))
                )
            )
            .padding(top = 48.dp, bottom = 32.dp, start = 20.dp, end = 20.dp)
    ) {
        Column {
            Text(
                "Good ${getTimeOfDay()} 👋",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 14.sp
            )
            Text(
                "FinMate",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text("Total Balance", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
            Text(
                CurrencyUtils.format(balance),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp,
                letterSpacing = (-1).sp
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IncomeExpensePill("Income", income, PrimaryGreen, "⬆", Modifier.weight(1f))
                IncomeExpensePill("Expense", expense, ErrorRed, "⬇", Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun IncomeExpensePill(
    label: String,
    amount: Double,
    color: Color,
    icon: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) { Text(icon, fontSize = 14.sp) }
        Column {
            Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
            Text(
                CurrencyUtils.formatShort(amount),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

// ── Savings Score Card ────────────────────────────────────────────
@Composable
fun SavingsScoreCard(score: Int, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val scoreColor = when {
        score >= 30 -> PrimaryGreen
        score >= 10 -> WarningAmber
        else -> ErrorRed
    }
    val scoreLabel = when {
        score >= 30 -> "Excellent 🏆"
        score >= 20 -> "Good 👍"
        score >= 10 -> "Fair ⚠️"
        else -> "Needs Work 🔴"
    }
    val animatedScore by animateFloatAsState(
        targetValue = score / 100f,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "score"
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Savings Health Score",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = scheme.onSurface
                    )
                    Text(scoreLabel, fontSize = 12.sp, color = scoreColor, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(scoreColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "$score",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = scoreColor
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(scoreColor.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedScore)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(scoreColor.copy(alpha = 0.7f), scoreColor)
                            )
                        )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                when {
                    score >= 30 -> "You're saving ${score}% of income. Keep it up! 🎉"
                    score >= 10 -> "Saving ${score}% — try to reach 30% for financial safety."
                    score > 0   -> "Only saving ${score}% — reduce expenses to build wealth."
                    else        -> "No savings yet. Start by tracking every expense!"
                },
                fontSize = 12.sp,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

// ── Spending Chart Card ───────────────────────────────────────────
//@Composable
//fun SpendingChartCard(
//    slices: List<DonutSlice>,
//    totalExpense: Double,
//    modifier: Modifier = Modifier
//) {
//    val scheme = MaterialTheme.colorScheme
//    Card(
//        modifier = modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(20.dp),
//        colors = CardDefaults.cardColors(containerColor = scheme.surface),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Column(modifier = Modifier.padding(16.dp)) {
//            Text(
//                "Spending Breakdown",
//                fontWeight = FontWeight.Bold,
//                fontSize = 15.sp,
//                color = scheme.onSurface
//            )
//            Text("by category", fontSize = 12.sp, color = scheme.onSurfaceVariant)
//            Spacer(modifier = Modifier.height(16.dp))
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                DonutChart(
//                    slices = slices,
//                    centerText = CurrencyUtils.formatShort(totalExpense),
//                    centerSubText = "spent",
//                    modifier = Modifier.size(140.dp),
//                    strokeWidth = 22.dp
//                )
//                Spacer(modifier = Modifier.width(16.dp))
//                Column(
//                    verticalArrangement = Arrangement.spacedBy(8.dp),
//                    modifier = Modifier.weight(1f)
//                ) {
//                    slices.forEach { slice ->
//                        val percent = if (slices.sumOf { it.value } > 0)
//                            (slice.value / slices.sumOf { it.value } * 100).toInt() else 0
//                        Row(
//                            verticalAlignment = Alignment.CenterVertically,
//                            horizontalArrangement = Arrangement.spacedBy(8.dp)
//                        ) {
//                            Box(
//                                Modifier
//                                    .size(10.dp)
//                                    .clip(CircleShape)
//                                    .background(slice.color)
//                            )
//                            Text(
//                                slice.label,
//                                fontSize = 12.sp,
//                                color = scheme.onSurface,
//                                modifier = Modifier.weight(1f)
//                            )
//                            Text(
//                                "$percent%",
//                                fontSize = 12.sp,
//                                color = scheme.onSurfaceVariant,
//                                fontWeight = FontWeight.SemiBold
//                            )
//                        }
//                    }
//                }
//            }
//        }
//    }
//}

// ── Weekly Chart Card ─────────────────────────────────────────────
//@Composable
//fun WeeklyChartCard(
//    weeklyData: Map<String, Double>,
//    modifier: Modifier = Modifier
//) {
//    val scheme = MaterialTheme.colorScheme
//    val weeklyTotal = weeklyData.values.sum()
//    Card(
//        modifier = modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(20.dp),
//        colors = CardDefaults.cardColors(containerColor = scheme.surface),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Column(modifier = Modifier.padding(16.dp)) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Column {
//                    Text(
//                        "This Week",
//                        fontWeight = FontWeight.Bold,
//                        fontSize = 15.sp,
//                        color = scheme.onSurface
//                    )
//                    Text("daily spending", fontSize = 12.sp, color = scheme.onSurfaceVariant)
//                }
//                Column(horizontalAlignment = Alignment.End) {
//                    Text(
//                        CurrencyUtils.format(weeklyTotal),
//                        fontWeight = FontWeight.ExtraBold,
//                        fontSize = 16.sp,
//                        color = ErrorRed
//                    )
//                    Text("total spent", fontSize = 11.sp, color = scheme.onSurfaceVariant)
//                }
//            }
//            Spacer(modifier = Modifier.height(16.dp))
//            WeeklyBarChart(
//                weeklyData = weeklyData,
//                modifier = Modifier.fillMaxWidth()
//            )
//        }
//    }
//}

//// ── Goal Preview Card — always dark style ─────────────────────────
//@Composable
//fun GoalPreviewCard(
//    goal: com.example.finmate.data.local.entity.GoalEntity,
//    modifier: Modifier = Modifier
//) {
//    val progress = (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
//    val daysLeft = DateUtils.daysRemaining(goal.deadline)
//    val animProgress by animateFloatAsState(
//        targetValue = progress,
//        animationSpec = tween(1000, easing = FastOutSlowInEasing),
//        label = "goal"
//    )
//    Card(
//        modifier = modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(20.dp),
//        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1D27)),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Column(modifier = Modifier.padding(16.dp)) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Row(
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.spacedBy(8.dp)
//                ) {
//                    Text("🎯", fontSize = 20.sp)
//                    Column {
//                        Text("Active Goal", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
//                        Text(
//                            goal.title,
//                            color = Color.White,
//                            fontWeight = FontWeight.Bold,
//                            fontSize = 15.sp
//                        )
//                    }
//                }
//                Box(
//                    modifier = Modifier
//                        .clip(RoundedCornerShape(8.dp))
//                        .background(PrimaryGreen.copy(alpha = 0.2f))
//                        .padding(horizontal = 10.dp, vertical = 4.dp)
//                ) {
//                    Text(
//                        "$daysLeft days left",
//                        color = PrimaryGreen,
//                        fontSize = 11.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//            Spacer(modifier = Modifier.height(12.dp))
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(8.dp)
//                    .clip(RoundedCornerShape(4.dp))
//                    .background(Color.White.copy(alpha = 0.1f))
//            ) {
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth(animProgress)
//                        .fillMaxHeight()
//                        .clip(RoundedCornerShape(4.dp))
//                        .background(
//                            Brush.horizontalGradient(
//                                colors = listOf(PrimaryGreen, Color(0xFF69F0AE))
//                            )
//                        )
//                )
//            }
//            Spacer(modifier = Modifier.height(8.dp))
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Text(
//                    CurrencyUtils.format(goal.savedAmount),
//                    color = PrimaryGreen,
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 13.sp
//                )
//                Text(
//                    "${(progress * 100).toInt()}% of ${CurrencyUtils.format(goal.targetAmount)}",
//                    color = Color.White.copy(alpha = 0.5f),
//                    fontSize = 12.sp
//                )
//            }
//        }
//    }
//}

// ── Daily Tip Card ────────────────────────────────────────────────
//@Composable
//fun DailyTipCard(tip: String, modifier: Modifier = Modifier) {
//    val isDark = MaterialTheme.extendedColors.isDark
//    Card(
//        modifier = modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(20.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = if (isDark) Color(0xFF2A2200) else Color(0xFFFFF8E1)
//        ),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Row(
//            modifier = Modifier.padding(16.dp),
//            verticalAlignment = Alignment.Top,
//            horizontalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            Text("💡", fontSize = 24.sp)
//            Column {
//                Text(
//                    "Tip of the Day",
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 13.sp,
//                    color = if (isDark) Color(0xFFFFD54F) else Color(0xFF8B6914)
//                )
//                Spacer(modifier = Modifier.height(2.dp))
//                Text(
//                    tip,
//                    fontSize = 13.sp,
//                    color = if (isDark) Color(0xFFFFE082) else Color(0xFF5D4037),
//                    lineHeight = 18.sp
//                )
//            }
//        }
//    }
//}

// ── Empty Transactions Card ───────────────────────────────────────
//@Composable
//fun EmptyTransactionsCard(modifier: Modifier = Modifier) {
//    val scheme = MaterialTheme.colorScheme
//    Card(
//        modifier = modifier
//            .fillMaxWidth()
//            .padding(top = 8.dp),
//        shape = RoundedCornerShape(20.dp),
//        colors = CardDefaults.cardColors(containerColor = scheme.surface),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(32.dp),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Text("💸", fontSize = 48.sp)
//            Spacer(modifier = Modifier.height(8.dp))
//            Text(
//                "No transactions yet",
//                fontWeight = FontWeight.Bold,
//                fontSize = 16.sp,
//                color = scheme.onSurface
//            )
//            Text(
//                "Tap + to log your first expense or income",
//                fontSize = 13.sp,
//                color = scheme.onSurfaceVariant
//            )
//        }
//    }
//}

// ─────────────────────────────────────────────────────────────────────────────
// HELPER FUNCTIONS — defined ONCE only
// ─────────────────────────────────────────────────────────────────────────────

// Returns greeting based on current hour
fun getTimeOfDay(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11  -> "Morning"
        in 12..16 -> "Afternoon"
        else      -> "Evening"
    }
}

// Builds map of day → total expense for current week
//fun buildWeeklyData(transactions: List<TransactionEntity>): Map<String, Double> {
//    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
//    val result = mutableMapOf<String, Double>()
//    days.forEach { result[it] = 0.0 }
//
//    val cal = Calendar.getInstance()
//    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
//    val daysFromMonday = (dayOfWeek - Calendar.MONDAY + 7) % 7
//    cal.add(Calendar.DAY_OF_YEAR, -daysFromMonday)
//    cal.set(Calendar.HOUR_OF_DAY, 0)
//    cal.set(Calendar.MINUTE, 0)
//    cal.set(Calendar.SECOND, 0)
//    cal.set(Calendar.MILLISECOND, 0)
//    val weekStart = cal.timeInMillis
//
//    transactions
//        .filter { it.type == "EXPENSE" && it.date >= weekStart }
//        .forEach { transaction ->
//            val txCal = Calendar.getInstance().apply { timeInMillis = transaction.date }
//            val dayIndex = (txCal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
//            val dayKey = days[dayIndex]
//            result[dayKey] = (result[dayKey] ?: 0.0) + transaction.amount
//        }
//
//    return result
//}