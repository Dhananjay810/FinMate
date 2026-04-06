// ui/screens/onboarding/OnboardingScreen.kt
// Shows 3 slides on first app launch explaining what the app does
// Only shown ONCE — after that the user goes straight to Home

package com.example.finmate.ui.screens.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finmate.ui.theme.PrimaryGreen
import com.example.finmate.ui.theme.AccentBlue
import kotlinx.coroutines.launch

// Data class to represent one onboarding slide
data class OnboardingPage(
    val emoji: String,
    val title: String,
    val description: String,
    val backgroundColor: List<Color>
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinished: () -> Unit) {

    // Define the 3 onboarding slides
    val pages = listOf(
        OnboardingPage(
            emoji = "📊",
            title = "Track Your Spending",
            description = "Log every expense and income in seconds. Know exactly where your money goes every day.",
            backgroundColor = listOf(Color(0xFF00C853), Color(0xFF009624))
        ),
        OnboardingPage(
            emoji = "🎯",
            title = "Set Savings Goals",
            description = "Create goals like 'Save for a trip' and watch your progress grow day by day.",
            backgroundColor = listOf(Color(0xFF2196F3), Color(0xFF0D47A1))
        ),
        OnboardingPage(
            emoji = "💡",
            title = "Get Smart Insights",
            description = "Understand your spending patterns and get personalized tips to save more money.",
            backgroundColor = listOf(Color(0xFFFF6B6B), Color(0xFFE53935))
        )
    )

    // PagerState tracks which slide is currently showing
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {

        // ── Swipeable Pages ───────────────────────────────────
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            OnboardingPage(page = pages[pageIndex])
        }

        // ── Bottom Controls (dots + button) ───────────────────
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Page indicator dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(pages.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (pagerState.currentPage == index) 24.dp else 8.dp, 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == index)
                                    Color.White
                                else
                                    Color.White.copy(alpha = 0.4f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Next / Get Started button
            Button(
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        // Go to next slide
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        // Last slide — finish onboarding
                        onFinished()
                    }
                },
                modifier = Modifier
                    .width(200.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = PrimaryGreen
                )
            ) {
                Text(
                    text = if (pagerState.currentPage == pages.size - 1) "Get Started 🚀" else "Next →",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Skip button (only show on first 2 slides)
            AnimatedVisibility(visible = pagerState.currentPage < pages.size - 1) {
                TextButton(onClick = onFinished) {
                    Text("Skip", color = Color.White.copy(alpha = 0.7f))
                }
            }
        }
    }
}

// ── Single Onboarding Page Layout ─────────────────────────────────
@Composable
fun OnboardingPage(page: OnboardingPage) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(colors = page.backgroundColor)
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            // Big emoji illustration
            Text(text = page.emoji, fontSize = 96.sp)

            Spacer(modifier = Modifier.height(32.dp))

            // Slide title
            Text(
                text = page.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Slide description
            Text(
                text = page.description,
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}