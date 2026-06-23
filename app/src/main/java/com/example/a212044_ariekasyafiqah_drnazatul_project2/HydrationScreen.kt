package com.example.a212044_ariekasyafiqah_drnazatul_project2

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.backgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onBackgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onPrimaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onSurfaceVariantLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.outlineVariantLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.secondaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.secondaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.surfaceContainerHighestLight

@Composable
fun HydrationScreen(navController: NavController, viewModel: MainViewModel) {
    // Local input state — does NOT update ViewModel until Save is pressed
    var waterInput by remember { mutableStateOf(viewModel.waterIntake.value) }

    val maxWater = 2000

    // Only the saved ViewModel value drives the display
    val savedWater = viewModel.waterIntake.value.toIntOrNull() ?: 0
    val rawProgress = (savedWater.toFloat() / maxWater).coerceIn(0f, 1f)
    val goalReached = savedWater >= maxWater

    // Animated progress — triggers when savedWater changes (i.e. after Save)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "waterProgress"
    )

    // Wave animation for goal reached
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val waveScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveScale"
    )

    val barTopColor by animateColorAsState(
        targetValue = if (goalReached) primaryLight else secondaryContainerLight,
        animationSpec = tween(600),
        label = "barTop"
    )
    val barBottomColor by animateColorAsState(
        targetValue = if (goalReached) secondaryLight else primaryContainerLight,
        animationSpec = tween(600),
        label = "barBottom"
    )

    val levels = listOf(500, 1000, 1500, 2000)

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(primaryContainerLight, backgroundLight)))
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                Text(
                    text = "Hydration 💧",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight
                )
                Text(
                    text = "Daily goal: 2000 ml",
                    fontSize = 14.sp,
                    color = onSurfaceVariantLight
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(backgroundLight)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                val emojiScale = if (goalReached) waveScale else 1f
                Text(
                    text = if (goalReached) "🌊" else "💧",
                    fontSize = (56 * emojiScale).sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Shows saved value only
                Text(
                    text = "$savedWater ml",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight
                )

                Text(
                    text = if (goalReached) "🎉 Daily goal reached!"
                    else "${(rawProgress * 100).toInt()}% of daily goal",
                    fontSize = 14.sp,
                    color = if (goalReached) primaryLight else onSurfaceVariantLight,
                    fontWeight = if (goalReached) FontWeight.Bold else FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Animated water bar — driven by savedWater
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(surfaceContainerHighestLight)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(animatedProgress)
                            .align(Alignment.BottomStart)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(listOf(barTopColor, barBottomColor))
                            )
                    )
                    levels.forEach { level ->
                        val levelFraction = 1f - (level.toFloat() / maxWater)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopStart)
                                .offset(y = (levelFraction * 200).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${level}ml",
                                fontSize = 11.sp,
                                color = onSurfaceVariantLight,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .height(1.dp)
                                    .width(60.dp)
                                    .background(outlineVariantLight)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Quick Add — saves immediately to ViewModel (these are one-tap actions)
                Text(
                    text = "Quick Add",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(250, 500, 750).forEach { amount ->
                        OutlinedButton(
                            onClick = {
                                val newVal = (savedWater + amount).coerceAtMost(maxWater)
                                viewModel.updateWater(newVal.toString())
                                waterInput = newVal.toString()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("+${amount}ml", fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Manual input — only saves on button press
                Text(
                    text = "Set Manually",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = waterInput,
                    onValueChange = { waterInput = it }, // only updates local state
                    label = { Text("Water Intake (ml)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = LocalTextStyle.current.copy(color = onBackgroundLight)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        // Only here does the ViewModel get updated
                        viewModel.updateWater(waterInput)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryLight,
                        contentColor = onPrimaryLight
                    )
                ) {
                    Text("Save", modifier = Modifier.padding(vertical = 6.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = {
                    viewModel.updateWater("0")
                    waterInput = "0"
                }) {
                    Text("Reset for today", color = onSurfaceVariantLight)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}