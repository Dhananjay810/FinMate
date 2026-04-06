// ui/screens/transactions/AddEditTransactionScreen.kt
// Expense and Income now have different colors, icons, and category lists
// Making both screens feel distinct and purposeful

package com.example.finmate.ui.screens.transactions

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finmate.data.local.entity.TransactionEntity
import com.example.finmate.ui.theme.*
import com.example.finmate.viewmodel.TransactionViewModel

// ── Expense Categories ────────────────────────────────────────────────────────
data class Category(val name: String, val emoji: String)

val EXPENSE_CATEGORIES = listOf(
    Category("Food", "🍔"),
    Category("Transport", "🚗"),
    Category("Shopping", "🛍"),
    Category("Health", "💊"),
    Category("Bills", "⚡"),
    Category("Entertainment", "🎬"),
    Category("Education", "📚"),
    Category("Other", "💳")
)

val INCOME_CATEGORIES = listOf(
    Category("Salary", "💼"),
    Category("Freelance", "💻"),
    Category("Business", "🏢"),
    Category("Investment", "📈"),
    Category("Gift", "🎁"),
    Category("Rental", "🏠"),
    Category("Bonus", "🎉"),
    Category("Other", "💰")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    viewModel: TransactionViewModel,
    transactionId: Int?,
    onDone: () -> Unit
) {
    val isEditing = transactionId != null
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val existing = remember(transactionId, transactions) {
        transactions.find { it.id == transactionId }
    }

    // ── Form State ────────────────────────────────────────────────
    var type by remember(existing) { mutableStateOf(existing?.type ?: "EXPENSE") }
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var amount by remember(existing) { mutableStateOf(existing?.amount?.toString() ?: "") }
    var selectedCategory by remember(existing) {
        mutableStateOf(existing?.category ?: EXPENSE_CATEGORIES[0].name)
    }
    var note by remember(existing) { mutableStateOf(existing?.note ?: "") }
    var titleError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    // ── Dynamic theme based on type ───────────────────────────────
    // When user switches type, colors and categories change instantly
    val isExpense = type == "EXPENSE"
    val themeColor = if (isExpense) ErrorRed else PrimaryGreen
    val themeLightColor = if (isExpense) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
    val themeGradient = if (isExpense)
        listOf(Color(0xFFE53935), Color(0xFFB71C1C))
    else
        listOf(Color(0xFF00C853), Color(0xFF009624))
    val scheme = MaterialTheme.colorScheme

    val currentCategories = if (isExpense) EXPENSE_CATEGORIES else INCOME_CATEGORIES
    val headerEmoji = if (isExpense) "💸" else "💰"
    val headerLabel = if (isExpense) "Track an Expense" else "Record Income"
    val headerSubLabel = if (isExpense) "Where did your money go?" else "What did you earn?"

    // When type switches, reset category to first of new list
    LaunchedEffect(type) {
        selectedCategory = currentCategories[0].name
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Transaction" else "Add Transaction") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isEditing && existing != null) {
                        IconButton(onClick = {
                            viewModel.deleteTransaction(existing)
                            onDone()
                        }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = ErrorRed
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // ── Colored Header Banner ─────────────────────────────
            // This is what makes Expense vs Income feel different immediately
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(colors = themeGradient)
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Text(headerEmoji, fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        headerLabel,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        headerSubLabel,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                }
            }

            // ── Form Content ──────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // ── Type Toggle ───────────────────────────────────
                // Animated toggle between Expense / Income
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF0F0F0))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // EXPENSE tab
                    TypeTab(
                        label = "💸 Expense",
                        isSelected = isExpense,
                        selectedColor = ErrorRed,
                        modifier = Modifier.weight(1f),
                        onClick = { type = "EXPENSE" }
                    )
                    // INCOME tab
                    TypeTab(
                        label = "💰 Income",
                        isSelected = !isExpense,
                        selectedColor = PrimaryGreen,
                        modifier = Modifier.weight(1f),
                        onClick = { type = "INCOME" }
                    )
                }

                // ── Title Field ───────────────────────────────────
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = false
                    },
                    label = { Text("Title *") },
                    placeholder = {
                        // Placeholder changes based on type
                        Text(
                            if (isExpense) "e.g. Lunch, Petrol, Movie..."
                            else "e.g. Monthly salary, Project payment..."
                        )
                    },
                    isError = titleError,
                    supportingText = { if (titleError) Text("Title is required") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor,
                        cursorColor = themeColor
                    )
                )

                // ── Amount Field ──────────────────────────────────
                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        amount = it
                        amountError = false
                    },
                    label = { Text("Amount (₹) *") },
                    placeholder = { Text("0.00") },
                    isError = amountError,
                    supportingText = { if (amountError) Text("Enter a valid amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    // Prefix shows + or - based on type
                    prefix = {
                        Text(
                            if (isExpense) "- " else "+ ",
                            color = themeColor,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor,
                        cursorColor = themeColor
                    )
                )

                // ── Category Section ──────────────────────────────
                Text(
                    "Category",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = scheme.surface
                )

                // Category grid — shows different options for Expense vs Income
                // AnimatedContent smoothly transitions when type switches
                AnimatedContent(
                    targetState = currentCategories,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "categories"
                ) { categories ->
                    CategoryGrid(
                        categories = categories,
                        selectedCategory = selectedCategory,
                        themeColor = themeColor,
                        themeLightColor = themeLightColor,
                        onCategorySelected = { selectedCategory = it }
                    )
                }

                // ── Note Field ────────────────────────────────────
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    placeholder = {
                        Text(
                            if (isExpense) "Any extra details about this expense..."
                            else "Source or details about this income..."
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor,
                        cursorColor = themeColor
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // ── Save Button ───────────────────────────────────
                Button(
                    onClick = {
                        titleError = title.isBlank()
                        amountError = amount.toDoubleOrNull() == null ||
                                amount.toDoubleOrNull()!! <= 0

                        if (!titleError && !amountError) {
                            val transaction = TransactionEntity(
                                id = existing?.id ?: 0,
                                title = title.trim(),
                                amount = amount.toDouble(),
                                type = type,
                                category = selectedCategory,
                                date = existing?.date ?: System.currentTimeMillis(),
                                note = note.trim()
                            )
                            if (isEditing) viewModel.updateTransaction(transaction)
                            else viewModel.addTransaction(transaction)
                            onDone()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = themeColor)
                ) {
                    Icon(
                        if (isEditing) Icons.Default.Edit else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isEditing) "Update Transaction" else
                            if (isExpense) "Save Expense" else "Save Income",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// ── Type Tab (Expense / Income toggle button) ─────────────────────────────────
@Composable
fun TypeTab(
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                // Selected tab gets colored background, unselected is transparent
                if (isSelected) selectedColor else Color.Transparent
            )
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        TextButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                label,
                color = if (isSelected) Color.White else scheme.onSurfaceVariant,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 14.sp
            )
        }
    }
}

// ── Category Grid ─────────────────────────────────────────────────────────────
// Shows categories as a 4-column emoji grid
@Composable
fun CategoryGrid(
    categories: List<Category>,
    selectedCategory: String,
    themeColor: Color,
    themeLightColor: Color,
    onCategorySelected: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    // Split into rows of 4
    val rows = categories.chunked(4)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { category ->
                    val isSelected = selectedCategory == category.name

                    // Each category chip
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) themeLightColor else Color(0xFFF5F5F5)
                            )
                            .then(
                                // Add colored border when selected
                                if (isSelected) Modifier.padding(2.dp) else Modifier
                            )
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TextButton(
                            onClick = { onCategorySelected(category.name) },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(category.emoji, fontSize = 22.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    category.name,
                                    fontSize = 10.sp,
                                    color = if (isSelected) themeColor else scheme.onSurfaceVariant,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Fill empty slots in last row so grid stays aligned
                repeat(4 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}