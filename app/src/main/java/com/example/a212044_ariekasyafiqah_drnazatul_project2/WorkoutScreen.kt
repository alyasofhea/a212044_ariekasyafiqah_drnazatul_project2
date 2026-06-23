package com.example.a212044_ariekasyafiqah_drnazatul_project2

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.backgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onBackgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onPrimaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onSurfaceVariantLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.secondaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.surfaceContainerLowestLight
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun WorkoutScreen(navController: NavController, viewModel: MainViewModel) {
    var titleInput by remember { mutableStateOf("") }
    var minutesInput by remember { mutableStateOf("") }
    var timeInput by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    // ── Collect live workouts from Room ───────────────────────────────────────
    val workouts by viewModel.workoutsFlow.collectAsState()

    val totalMinutes = workouts.sumOf { it.minutes.toIntOrNull() ?: 0 }

    if (showAddDialog) {
        AddWorkoutDialog(
            title = titleInput,
            minutes = minutesInput,
            time = timeInput,
            onTitleChange = { titleInput = it },
            onMinutesChange = { minutesInput = it },
            onTimeChange = { timeInput = it },
            onDismiss = { showAddDialog = false },
            onSave = {
                if (titleInput.isNotBlank() && minutesInput.isNotBlank()) {
                    viewModel.addWorkout(titleInput, minutesInput, timeInput)
                    titleInput = ""
                    minutesInput = ""
                    timeInput = ""
                    showAddDialog = false
                }
            }
        )
    }

    selectedDate?.let { date ->
        DayWorkoutDialog(
            date = date,
            workouts = workouts.filter { it.date == date },
            onDismiss = { selectedDate = null }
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(primaryContainerLight, backgroundLight)))
                .padding(padding)
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                Text(
                    text = "Workout 🏋️",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${workouts.size} sessions",
                        fontSize = 14.sp,
                        color = onSurfaceVariantLight
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(onSurfaceVariantLight.copy(alpha = 0.4f))
                    )
                    Text(
                        text = "$totalMinutes mins total",
                        fontSize = 14.sp,
                        color = onSurfaceVariantLight
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(backgroundLight)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Month navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                        Text("◀")
                    }
                    Text(
                        text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = onBackgroundLight
                    )
                    TextButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                        Text("▶")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Day of week headers
                val dayHeaders = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                Row(modifier = Modifier.fillMaxWidth()) {
                    dayHeaders.forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            color = onSurfaceVariantLight,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Calendar grid
                val firstDay = currentMonth.atDay(1)
                val daysInMonth = currentMonth.lengthOfMonth()
                val firstDayOfWeek = firstDay.dayOfWeek.value
                val totalCells = firstDayOfWeek - 1 + daysInMonth
                val rows = (totalCells + 6) / 7
                var dayCount = 1

                for (row in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            if (cellIndex < firstDayOfWeek - 1 || dayCount > daysInMonth) {
                                Box(modifier = Modifier.weight(1f).height(52.dp))
                            } else {
                                val date = currentMonth.atDay(dayCount)
                                val hasWorkout = workouts.any { it.date == date }
                                val isToday = date == LocalDate.now()

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                isToday -> primaryContainerLight
                                                hasWorkout -> secondaryContainerLight
                                                else -> surfaceContainerLowestLight
                                            }
                                        )
                                        .clickable { selectedDate = date },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$dayCount",
                                            fontSize = 13.sp,
                                            fontWeight = if (isToday) FontWeight.Bold
                                            else FontWeight.Normal,
                                            color = onBackgroundLight
                                        )
                                        if (hasWorkout) {
                                            Text(text = "🏋️", fontSize = 10.sp)
                                        }
                                    }
                                }
                                dayCount++
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Recent sessions
                if (workouts.isNotEmpty()) {
                    Text(
                        text = "Recent Sessions",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackgroundLight
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    workouts.take(5).forEach { workout ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .animateContentSize(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = surfaceContainerLowestLight
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "🏋️", fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = workout.title,
                                            fontWeight = FontWeight.SemiBold,
                                            color = onBackgroundLight
                                        )
                                        Text(
                                            text = "${workout.minutes} min · ${workout.time}",
                                            fontSize = 12.sp,
                                            color = onSurfaceVariantLight
                                        )
                                    }
                                }
                                Text(
                                    text = workout.date.format(
                                        DateTimeFormatter.ofPattern("MMM d")
                                    ),
                                    fontSize = 12.sp,
                                    color = onSurfaceVariantLight
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun AddWorkoutDialog(
    title: String, minutes: String, time: String,
    onTitleChange: (String) -> Unit,
    onMinutesChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = backgroundLight)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "🏋️ Log Workout",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Workout Type") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(color = onBackgroundLight)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = minutes,
                    onValueChange = onMinutesChange,
                    label = { Text("Duration (minutes)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(color = onBackgroundLight)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = time,
                    onValueChange = onTimeChange,
                    label = { Text("Time (e.g. 7:00 AM)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(color = onBackgroundLight)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cancel") }
                    Button(
                        onClick = onSave,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryLight)
                    ) { Text("Save") }
                }
            }
        }
    }
}

@Composable
fun DayWorkoutDialog(
    date: LocalDate,
    workouts: List<Workout>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = backgroundLight)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = date.format(DateTimeFormatter.ofPattern("EEEE, MMM d")),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (workouts.isEmpty()) {
                    Text(
                        text = "No workouts logged 🐱\nTap + to add one!",
                        color = onSurfaceVariantLight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    workouts.forEach { workout ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = primaryContainerLight
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "🏋️", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = workout.title,
                                        fontWeight = FontWeight.Bold,
                                        color = onBackgroundLight
                                    )
                                    Text(
                                        text = "${workout.minutes} min · ${workout.time}",
                                        fontSize = 12.sp,
                                        color = onSurfaceVariantLight
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryLight)
                ) { Text("Close") }
            }
        }
    }
}