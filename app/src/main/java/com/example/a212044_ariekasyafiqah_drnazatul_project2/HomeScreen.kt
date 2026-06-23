package com.example.a212044_ariekasyafiqah_drnazatul_project2

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.*
import java.time.LocalDate

private val dailyQuotes = listOf(
    "Every drop counts 💧" to "Stay hydrated today!",
    "Small steps, big wins 🚶" to "Consistency is key.",
    "Your body is your home 🏠" to "Take care of it.",
    "Rest is productive too 😴" to "Recovery matters.",
    "Move with intention 🎯" to "Make it count.",
    "Fuel well, feel well 🥗" to "Nourish yourself.",
    "Progress over perfection 🌱" to "Keep growing.",
    "Breathe. You've got this 🧘" to "One day at a time."
)

@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    val user = viewModel.userName.value
    val nickname = viewModel.userNickname.value
    var showSleepDialog by remember { mutableStateOf(false) }

    val sleepEntries by viewModel.sleepFlow.collectAsState()
    val todaySleep = sleepEntries.firstOrNull {
        it.date == LocalDate.now()
    }?.hours ?: 0f

    val workouts by viewModel.workoutsFlow.collectAsState()

    val quoteIndex = remember { LocalDate.now().dayOfYear % dailyQuotes.size }
    val (quote, quoteSubtitle) = dailyQuotes[quoteIndex]

    val streak = remember(workouts.size) {
        var count = 0
        var day = LocalDate.now()
        while (true) {
            val hasActivity = workouts.any { it.date == day } ||
                    (day == LocalDate.now() && (viewModel.waterIntake.value.toIntOrNull() ?: 0) > 0)
            if (hasActivity) { count++; day = day.minusDays(1) } else break
        }
        count
    }

    val infiniteTransition = rememberInfiniteTransition(label = "catBounce")
    val catOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -12f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "catY"
    )

    if (showSleepDialog) {
        SleepDialog(viewModel = viewModel, onDismiss = { showSleepDialog = false })
    }

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(primaryContainerLight, secondaryContainerLight, backgroundLight)
                        )
                    )
            )

            FloatingBubbles()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // ── Header ──────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(primaryLight.copy(alpha = 0.18f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "PawLife 🐾",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryLight,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (nickname.isNotBlank()) "Hi, $nickname! 👋"
                            else if (user.isNotBlank()) "Hi, $user! 👋"
                            else "Today 🌸",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = onBackgroundLight
                        )
                        Text(
                            text = "Keep up your healthy habits 💖",
                            fontSize = 13.sp,
                            color = onSurfaceVariantLight
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(primaryContainerLight)
                            .clickable { navController.navigate("profile") },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = viewModel.userAvatar.value, fontSize = 28.sp)
                    }
                }

                // ── Bouncing cat ────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .offset(y = catOffsetY.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.cat),
                        contentDescription = "Cat",
                        modifier = Modifier.size(160.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ── White card area ─────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                        .background(backgroundLight)
                        .padding(20.dp)
                ) {
                    // Daily Quote card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = secondaryContainerLight),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "🌟", fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = quote,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = onBackgroundLight
                                )
                                Text(
                                    text = quoteSubtitle,
                                    fontSize = 12.sp,
                                    color = onSurfaceVariantLight
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Streak card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (streak > 0) Color(0xFFFFE0B2)
                            else surfaceContainerLowestLight
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🔥", fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (streak > 0) "$streak day streak!"
                                        else "Start your streak!",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = onBackgroundLight
                                    )
                                    Text(
                                        text = if (streak > 0) "You're on fire — keep it up 🎯"
                                        else "Log a workout or water today",
                                        fontSize = 12.sp,
                                        color = onSurfaceVariantLight
                                    )
                                }
                            }
                            if (streak > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFFF6D00).copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "$streak",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp,
                                        color = Color(0xFFE65100)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Activity",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackgroundLight
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ClickableDashboardCard(
                            modifier = Modifier.weight(1f),
                            emoji = "💧",
                            title = "Hydration",
                            value = "${viewModel.waterIntake.value} ml",
                            onClick = { navController.navigate("hydration") }
                        )
                        ClickableDashboardCard(
                            modifier = Modifier.weight(1f),
                            emoji = "🏋️",
                            title = "Workout",
                            value = "${workouts.size} Sessions",
                            onClick = { navController.navigate("workout") }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ClickableDashboardCard(
                            modifier = Modifier.weight(1f),
                            emoji = "😴",
                            title = "Sleep",
                            value = "${"%.1f".format(todaySleep)} hrs",
                            onClick = { showSleepDialog = true }
                        )
                        ClickableDashboardCard(
                            modifier = Modifier.weight(1f),
                            emoji = "🎯",
                            title = "Tasks",
                            value = "Tap to view",
                            onClick = { navController.navigate("task") }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Quick Actions",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackgroundLight
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { navController.navigate("workout") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryContainerLight,
                            contentColor = onPrimaryContainerLight
                        )
                    ) {
                        Text(
                            "🏋️  Log a Workout",
                            modifier = Modifier.padding(vertical = 6.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { navController.navigate("hydration") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = secondaryContainerLight,
                            contentColor = onSecondaryContainerLight
                        )
                    ) {
                        Text(
                            "💧  Log Water Intake",
                            modifier = Modifier.padding(vertical = 6.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { navController.navigate("weather") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryContainerLight,
                            contentColor = onPrimaryContainerLight
                        )
                    ) {
                        Text(
                            "🌤️  Check Outdoor Conditions",
                            modifier = Modifier.padding(vertical = 6.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { navController.navigate("community") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = secondaryContainerLight,
                            contentColor = onSecondaryContainerLight
                        )
                    ) {
                        Text(
                            "🌍  Community Feed",
                            modifier = Modifier.padding(vertical = 6.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun FloatingBubbles() {
    val infiniteTransition = rememberInfiniteTransition(label = "bubbles")
    val offset1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Reverse), label = "b1"
    )
    val offset2 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = -15f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse), label = "b2"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .offset(x = 30.dp, y = (100 + offset1).dp)
                .clip(CircleShape)
                .background(primaryLight.copy(alpha = 0.15f))
        )
        Box(
            modifier = Modifier
                .size(50.dp)
                .offset(x = 280.dp, y = (60 + offset2).dp)
                .clip(CircleShape)
                .background(secondaryLight.copy(alpha = 0.15f))
        )
        Box(
            modifier = Modifier
                .size(35.dp)
                .offset(x = 200.dp, y = (140 + offset1).dp)
                .clip(CircleShape)
                .background(tertiaryLight.copy(alpha = 0.15f))
        )
        Box(
            modifier = Modifier
                .size(60.dp)
                .offset(x = 10.dp, y = (200 + offset2).dp)
                .clip(CircleShape)
                .background(primaryContainerLight.copy(alpha = 0.4f))
        )
    }
}

@Composable
fun ClickableDashboardCard(
    modifier: Modifier = Modifier,
    emoji: String,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceContainerLowestLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontSize = 12.sp, color = onSurfaceVariantLight)
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = onBackgroundLight
            )
        }
    }
}