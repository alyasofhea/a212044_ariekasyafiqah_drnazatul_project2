package com.example.a212044_ariekasyafiqah_drnazatul_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.surfaceContainerLowestLight
import java.time.LocalDate

@Composable
fun ProfileScreen(navController: NavController, viewModel: MainViewModel) {
    // All local — only written to ViewModel when Save is tapped
    var name by remember { mutableStateOf(viewModel.userName.value) }
    var nickname by remember { mutableStateOf(viewModel.userNickname.value) }
    var gender by remember { mutableStateOf(viewModel.userGender.value) }
    var height by remember { mutableStateOf(viewModel.userHeight.value) }
    var weight by remember { mutableStateOf(viewModel.userWeight.value) }
    var birthday by remember { mutableStateOf(viewModel.userBirthday.value) }
    var showAvatarPicker by remember { mutableStateOf(false) }
    var savedMessage by remember { mutableStateOf(false) }

    // ── Collect live data from Room ───────────────────────────────────────────
    val workouts by viewModel.workoutsFlow.collectAsState()
    val sleepEntries by viewModel.sleepFlow.collectAsState()
    val todaySleep = sleepEntries.firstOrNull {
        it.date == LocalDate.now()
    }?.hours ?: 0f

    val avatarOptions = listOf("🐱", "🐶", "🐰", "🦊", "🐻", "🐼", "🐨", "🐸")

    if (showAvatarPicker) {
        AlertDialog(
            onDismissRequest = { showAvatarPicker = false },
            title = { Text("Pick your avatar 🎀") },
            text = {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        avatarOptions.take(4).forEach { avatar ->
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(primaryContainerLight)
                                    .clickable {
                                        viewModel.updateAvatar(avatar)
                                        showAvatarPicker = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = avatar, fontSize = 28.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        avatarOptions.drop(4).forEach { avatar ->
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(primaryContainerLight)
                                    .clickable {
                                        viewModel.updateAvatar(avatar)
                                        showAvatarPicker = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = avatar, fontSize = 28.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAvatarPicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(primaryContainerLight, backgroundLight))
                )
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                Text(
                    text = "Profile 👤",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight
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

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(primaryContainerLight)
                        .clickable { showAvatarPicker = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = viewModel.userAvatar.value, fontSize = 52.sp)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap to change avatar",
                    fontSize = 12.sp,
                    color = onSurfaceVariantLight
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (viewModel.userNickname.value.isNotBlank()) viewModel.userNickname.value
                    else if (viewModel.userName.value.isNotBlank()) viewModel.userName.value
                    else "Your Name",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight
                )
                Text(
                    text = "PawLife Member 💖",
                    fontSize = 13.sp,
                    color = onSurfaceVariantLight
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Stats row — now reads from live Room flows
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(Modifier.weight(1f), "🏋️", "Workouts", "${workouts.size}")
                    StatCard(Modifier.weight(1f), "💧", "Water", "${viewModel.waterIntake.value}ml")
                    StatCard(Modifier.weight(1f), "😴", "Sleep", "${"%.1f".format(todaySleep)}h")
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Personal Info",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(12.dp))

                ProfileField("Full Name", name) { name = it }
                Spacer(modifier = Modifier.height(8.dp))
                ProfileField("Nickname", nickname) { nickname = it }
                Spacer(modifier = Modifier.height(8.dp))
                ProfileField("Birthday (DD/MM/YYYY)", birthday) { birthday = it }
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Gender",
                    fontSize = 13.sp,
                    color = onSurfaceVariantLight,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Female 👩", "Male 👨", "Other 🌈").forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            label = { Text(g, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primaryContainerLight,
                                selectedLabelColor = onBackgroundLight
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        ProfileField("Height (cm)", height) { height = it }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        ProfileField("Weight (kg)", weight) { weight = it }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        viewModel.updateName(name)
                        viewModel.updateNickname(nickname)
                        viewModel.updateGender(gender)
                        viewModel.updateHeight(height)
                        viewModel.updateWeight(weight)
                        viewModel.updateBirthday(birthday)
                        savedMessage = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryLight,
                        contentColor = onPrimaryLight
                    )
                ) {
                    Text(
                        "Save Profile 💾",
                        modifier = Modifier.padding(vertical = 6.dp),
                        fontWeight = FontWeight.Bold
                    )
                }

                if (savedMessage) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "✅ Profile saved!",
                        fontSize = 13.sp,
                        color = primaryLight,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun ProfileField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        textStyle = LocalTextStyle.current.copy(color = onBackgroundLight)
    )
}

@Composable
fun StatCard(modifier: Modifier, emoji: String, label: String, value: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceContainerLowestLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = onBackgroundLight
            )
            Text(text = label, fontSize = 11.sp, color = onSurfaceVariantLight)
        }
    }
}