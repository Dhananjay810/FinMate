package com.example.finmate.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finmate.data.local.entity.TransactionEntity
import com.example.finmate.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TransactionItem(
    transaction: TransactionEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // All colors from theme — auto switches dark/light
    val scheme = MaterialTheme.colorScheme
    val isExpense = transaction.type == "EXPENSE"
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    val dateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category icon circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(getCategoryColor(transaction.category).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(getCategoryEmoji(transaction.category), fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title and category
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    transaction.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    color = scheme.onSurface
                )
                Text(
                    transaction.category,
                    fontSize = 12.sp,
                    color = scheme.onSurfaceVariant
                )
            }

            // Amount and date
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${if (isExpense) "-" else "+"} ${currencyFormat.format(transaction.amount)}",
                    color = if (isExpense) ErrorRed else PrimaryGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    dateFormat.format(Date(transaction.date)),
                    fontSize = 11.sp,
                    color = scheme.onSurfaceVariant
                )
            }
        }
    }
}

// Returns color for category
fun getCategoryColor(category: String): Color {
    return when (category.lowercase()) {
        "food", "dining"             -> FoodColor
        "transport"                  -> TransportColor
        "shopping"                   -> ShoppingColor
        "entertainment"              -> EntertainmentColor
        "health"                     -> HealthColor
        "utilities", "bills"         -> UtilitiesColor
        "salary", "freelance",
        "business", "investment"     -> SalaryColor
        else                         -> OtherColor
    }
}

// Returns emoji for category
fun getCategoryEmoji(category: String): String {
    return when (category.lowercase()) {
        "food", "dining"   -> "🍔"
        "transport"        -> "🚗"
        "shopping"         -> "🛍"
        "entertainment"    -> "🎬"
        "health"           -> "💊"
        "utilities","bills"-> "⚡"
        "salary"           -> "💼"
        "freelance"        -> "💻"
        "business"         -> "🏢"
        "investment"       -> "📈"
        "gift"             -> "🎁"
        "education"        -> "📚"
        "rental"           -> "🏠"
        "bonus"            -> "🎉"
        else               -> "💳"
    }
}