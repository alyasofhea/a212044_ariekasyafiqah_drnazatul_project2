package com.example.a212044_ariekasyafiqah_drnazatul_project2

import androidx.compose.animation.*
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.backgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onBackgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onPrimaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onSurfaceVariantLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.secondaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.surfaceContainerLowestLight
import kotlin.random.Random

private val confettiColors = listOf(
    Color(0xFFFF6B6B), Color(0xFFFFD93D), Color(0xFF6BCB77),
    Color(0xFF4D96FF), Color(0xFFFF922B), Color(0xFFC77DFF)
)

private data class Particle(
    val x: Float,
    val color: Color,
    val size: Float,
    val speed: Float,
    val wobble: Float
)

@Composable
fun TaskScreen(navController: NavController, viewModel: MainViewModel) {

    // ── Collect live tasks from Room ──────────────────────────────────────────
    val tasks by viewModel.tasksFlow.collectAsState()

    val completedCount = tasks.count { it.isChecked }
    val allDone = tasks.isNotEmpty() && completedCount == tasks.size

    // Add-task dialog state
    var showAddDialog by remember { mutableStateOf(false) }
    var newTaskLabel by remember { mutableStateOf("") }
    var newTaskEmoji by remember { mutableStateOf("⭐") }
    var newTaskSubtitle by remember { mutableStateOf("") }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = backgroundLight,
            title = {
                Text("Add Task ✨", fontWeight = FontWeight.Bold, color = onBackgroundLight)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTaskEmoji,
                        onValueChange = { if (it.length <= 2) newTaskEmoji = it },
                        label = { Text("Emoji") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = LocalTextStyle.current.copy(color = onBackgroundLight)
                    )
                    OutlinedTextField(
                        value = newTaskLabel,
                        onValueChange = { newTaskLabel = it },
                        label = { Text("Task Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = LocalTextStyle.current.copy(color = onBackgroundLight)
                    )
                    OutlinedTextField(
                        value = newTaskSubtitle,
                        onValueChange = { newTaskSubtitle = it },
                        label = { Text("Subtitle (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = LocalTextStyle.current.copy(color = onBackgroundLight)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTaskLabel.isNotBlank()) {
                            viewModel.addTask(
                                emoji    = newTaskEmoji.ifBlank { "⭐" },
                                label    = newTaskLabel,
                                subtitle = newTaskSubtitle.ifBlank { "Custom task" }
                            )
                            newTaskLabel = ""; newTaskEmoji = "⭐"; newTaskSubtitle = ""
                            showAddDialog = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryLight)
                ) { Text("Add") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showAddDialog = false },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        bottomBar = { BottomBar(navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = primaryLight,
                contentColor = onPrimaryLight,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(primaryContainerLight, backgroundLight)))
                .padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                    Text(
                        text = "Daily Tasks 🎀",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackgroundLight
                    )
                    Text(
                        text = "$completedCount of ${tasks.size} done · Keep going! ✨",
                        fontSize = 14.sp,
                        color = onSurfaceVariantLight
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                        .background(backgroundLight)
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Progress bar
                    LinearProgressIndicator(
                        progress = { if (tasks.isEmpty()) 0f else completedCount.toFloat() / tasks.size },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = primaryLight,
                        trackColor = primaryContainerLight
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${if (tasks.isEmpty()) 0 else (completedCount.toFloat() / tasks.size * 100).toInt()}% complete 🌸",
                        fontSize = 12.sp,
                        color = onSurfaceVariantLight
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    tasks.forEach { task ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .animateContentSize(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (task.isChecked) primaryContainerLight
                                else surfaceContainerLowestLight
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = if (task.isChecked) 0.dp else 2.dp
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (task.isChecked) primaryLight.copy(alpha = 0.2f)
                                                else primaryContainerLight
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = task.emoji, fontSize = 22.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = task.label,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp,
                                            color = onBackgroundLight
                                        )
                                        Text(
                                            text = task.subtitle,
                                            fontSize = 12.sp,
                                            color = onSurfaceVariantLight
                                        )
                                    }
                                }
                                Checkbox(
                                    checked = task.isChecked,
                                    onCheckedChange = { checked ->
                                        viewModel.toggleTask(task.id, checked)
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = primaryLight,
                                        uncheckedColor = onSurfaceVariantLight
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Confetti overlay when all done
            AnimatedVisibility(
                visible = allDone,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300))
            ) {
                ConfettiCelebration()
            }
        }
    }
}

@Composable
fun ConfettiCelebration() {
    val particles = remember {
        List(60) {
            Particle(
                x = Random.nextFloat(),
                color = confettiColors[Random.nextInt(confettiColors.size)],
                size = Random.nextFloat() * 10f + 6f,
                speed = Random.nextFloat() * 0.5f + 0.5f,
                wobble = Random.nextFloat() * 40f - 20f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val fallProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing)),
        label = "fall"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
                .fillMaxWidth()
                .animateContentSize(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = secondaryContainerLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val pulseTransition = rememberInfiniteTransition(label = "pulse")
                val trophyScale by pulseTransition.animateFloat(
                    initialValue = 1f, targetValue = 1.25f,
                    animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
                    label = "trophy"
                )
                Text(text = "🏆", fontSize = (48 * trophyScale).sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "All tasks complete!",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = onBackgroundLight
                )
                Text(
                    text = "You crushed it today 🎉",
                    fontSize = 14.sp,
                    color = onSurfaceVariantLight
                )
            }
        }

        particles.forEach { p ->
            val yFraction = ((fallProgress * p.speed + p.x) % 1f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.TopStart)
            ) {
                Box(
                    modifier = Modifier
                        .offset(
                            x = (p.x * 360 + p.wobble * kotlin.math.sin(fallProgress * 6.28f * p.speed).toFloat()).dp,
                            y = (yFraction * 700).dp
                        )
                        .size(p.size.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(p.color.copy(alpha = 0.85f))
                        .alpha(1f - yFraction * 0.5f)
                )
            }
        }
    }
}