package com.example.finmate.ui.screens.goals

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finmate.data.local.entity.GoalEntity
import com.example.finmate.ui.theme.*
import com.example.finmate.utils.CurrencyUtils
import com.example.finmate.utils.DateUtils
import com.example.finmate.viewmodel.GoalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(viewModel: GoalViewModel) {
    val goals by viewModel.allGoals.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme

    val completedCount = goals.count { it.isCompleted }
    val totalGoals = goals.size

    // FAB hide/show on scroll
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
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Goals", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = scheme.onBackground)
                        Text("Build better money habits", fontSize = 12.sp, color = scheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = scheme.background)
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = isFabVisible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = AccentBlue,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("New Goal", fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Stats row
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("🏆", "$completedCount", "Completed", PrimaryGreen, Modifier.weight(1f))
                    StatCard("🎯", "${goals.count { !it.isCompleted }}", "Active", AccentBlue, Modifier.weight(1f))
                    StatCard("💰", CurrencyUtils.formatShort(goals.sumOf { it.savedAmount }), "Total Saved", AccentOrange, Modifier.weight(1f))
                }
            }

            item { StreakCard(goals.size) }

            if (totalGoals > 0) {
                item { XPProgressCard(completedCount, totalGoals) }
            }

            if (goals.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎯", fontSize = 64.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No goals yet", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = scheme.onSurface)
                            Text("Set your first savings goal!", fontSize = 13.sp, color = scheme.onSurfaceVariant)
                        }
                    }
                }
            }

            items(goals) { goal ->
                GoalCard(
                    goal = goal,
                    onAddMoney = { amount -> viewModel.addToGoal(goal, amount) },
                    onDelete = { viewModel.deleteGoal(goal) }
                )
            }
        }
    }

    if (showAddDialog) {
        AddGoalDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, target ->
                viewModel.addGoal(
                    GoalEntity(
                        title = title,
                        targetAmount = target,
                        savedAmount = 0.0,
                        deadline = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000)
                    )
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
fun StatCard(emoji: String, value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) { Text(emoji, fontSize = 18.sp) }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = color)
            Text(label, fontSize = 10.sp, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
fun StreakCard(goalCount: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "fire")
    val fireScale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(600, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "fireScale"
    )
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(brush = Brush.linearGradient(colors = listOf(Color(0xFFFF6D00), Color(0xFFFF8F00))))
            .padding(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Daily Streak", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                Text("$goalCount Goals Active!", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Keep logging daily to build momentum 💪", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
            Text("🔥", fontSize = (48 * fireScale).sp)
        }
    }
}

@Composable
fun XPProgressCard(completed: Int, total: Int) {
    val scheme = MaterialTheme.colorScheme
    val level = completed + 1
    val xpProgress = if (total > 0) completed.toFloat() / total else 0f
    val animXP by animateFloatAsState(targetValue = xpProgress, animationSpec = tween(1000, easing = FastOutSlowInEasing), label = "xp")
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Saver Level $level", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = AccentPurple)
                    Text("$completed of $total goals completed", fontSize = 12.sp, color = scheme.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape)
                        .background(brush = Brush.linearGradient(colors = listOf(AccentPurple, Color(0xFF651FFF)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$level", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(AccentPurple.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(animXP).fillMaxHeight().clip(RoundedCornerShape(5.dp))
                        .background(brush = Brush.horizontalGradient(colors = listOf(AccentPurple, Color(0xFFEA80FC))))
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Complete more goals to level up! 🚀", fontSize = 12.sp, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
fun GoalCard(goal: GoalEntity, onAddMoney: (Double) -> Unit, onDelete: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val progress = (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
    val daysLeft = DateUtils.daysRemaining(goal.deadline)
    var showAddMoneyDialog by remember { mutableStateOf(false) }
    val animProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(1000, easing = FastOutSlowInEasing), label = "progress")

    val progressColor = when {
        progress >= 1f    -> PrimaryGreen
        progress >= 0.7f  -> AccentBlue
        progress >= 0.4f  -> WarningAmber
        else              -> ErrorRed
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(progressColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) { Text(if (goal.isCompleted) "✅" else "🎯", fontSize = 22.sp) }
                    Column {
                        Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = scheme.onSurface)
                        Text(
                            if (goal.isCompleted) "Goal Achieved! 🎉" else "$daysLeft days remaining",
                            fontSize = 12.sp,
                            color = if (goal.isCompleted) PrimaryGreen else scheme.onSurfaceVariant
                        )
                    }
                }
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(progressColor.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("${(progress * 100).toInt()}%", color = progressColor, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(progressColor.copy(alpha = 0.12f))) {
                Box(
                    modifier = Modifier.fillMaxWidth(animProgress).fillMaxHeight().clip(RoundedCornerShape(5.dp))
                        .background(brush = Brush.horizontalGradient(colors = listOf(progressColor.copy(alpha = 0.7f), progressColor)))
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Saved: ${CurrencyUtils.format(goal.savedAmount)}", fontSize = 13.sp, color = progressColor, fontWeight = FontWeight.SemiBold)
                Text("Target: ${CurrencyUtils.format(goal.targetAmount)}", fontSize = 13.sp, color = scheme.onSurfaceVariant)
            }
            if (!goal.isCompleted) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showAddMoneyDialog = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = progressColor)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Money", fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", fontSize = 13.sp)
                    }
                }
            }
        }
    }

    if (showAddMoneyDialog) {
        var inputAmount by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddMoneyDialog = false },
            title = { Text("Add to \"${goal.title}\"") },
            text = {
                OutlinedTextField(
                    value = inputAmount,
                    onValueChange = { inputAmount = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = PrimaryGreen) }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        inputAmount.toDoubleOrNull()?.let {
                            onAddMoney(it)
                            showAddMoneyDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) { Text("Add Money") }
            },
            dismissButton = {
                TextButton(onClick = { showAddMoneyDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AddGoalDialog(onDismiss: () -> Unit, onConfirm: (String, Double) -> Unit) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🎯 New Savings Goal", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal name") },
                    placeholder = { Text("e.g. Save for iPhone 16") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Target amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = PrimaryGreen) }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val a = amount.toDoubleOrNull()
                    if (title.isNotBlank() && a != null && a > 0) onConfirm(title.trim(), a)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) { Text("Create Goal 🚀") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}