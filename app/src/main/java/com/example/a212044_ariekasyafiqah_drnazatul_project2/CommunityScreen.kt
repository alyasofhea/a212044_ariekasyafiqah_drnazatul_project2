package com.example.a212044_ariekasyafiqah_drnazatul_project2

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
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.*
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.backgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onBackgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onPrimaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onSurfaceVariantLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.secondaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.surfaceContainerLowestLight
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CommunityScreen(navController: NavController, viewModel: MainViewModel) {

    var activityInput by remember { mutableStateOf("") }
    var minutesInput by remember { mutableStateOf("") }
    val firestoreState = viewModel.firestoreState.value
    val posts = viewModel.communityPosts.value

    LaunchedEffect(Unit) {
        viewModel.loadCommunityPosts()
    }

    // Reset state when success so button works again
    LaunchedEffect(firestoreState) {
        if (firestoreState is FirestoreUiState.Success) {
            viewModel.loadCommunityPosts()
        }
    }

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
                    text = "Community 🌍",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight
                )
                Text(
                    text = "Share your workout with the world",
                    fontSize = 14.sp,
                    color = onSurfaceVariantLight
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(backgroundLight)
                    .padding(20.dp)
            ) {
                // Share card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = primaryContainerLight),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Share to Community 💪",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = onBackgroundLight
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = activityInput,
                            onValueChange = { activityInput = it },
                            label = { Text("Activity (e.g. Running)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            textStyle = LocalTextStyle.current.copy(color = onBackgroundLight)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = minutesInput,
                            onValueChange = { minutesInput = it },
                            label = { Text("Duration (minutes)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            textStyle = LocalTextStyle.current.copy(color = onBackgroundLight)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (activityInput.isNotBlank() && minutesInput.isNotBlank()) {
                                    viewModel.shareWorkoutToCommunity(activityInput, minutesInput)
                                    activityInput = ""
                                    minutesInput = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            enabled = firestoreState !is FirestoreUiState.Loading,
                            colors = ButtonDefaults.buttonColors(containerColor = primaryLight)
                        ) {
                            if (firestoreState is FirestoreUiState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = onPrimaryLight,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Share 🌍", fontWeight = FontWeight.Bold)
                            }
                        }

                        when (firestoreState) {
                            is FirestoreUiState.Success -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "✅ Shared to community!",
                                    color = primaryLight,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            is FirestoreUiState.Error -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "⚠️ ${firestoreState.message}",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 13.sp
                                )
                            }
                            else -> {}
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Community Feed 🏆",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackgroundLight
                    )
                    TextButton(onClick = { viewModel.loadCommunityPosts() }) {
                        Text("Refresh", color = primaryLight, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (posts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🐾", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No posts yet — be the first!",
                                color = onSurfaceVariantLight,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    posts.forEach { post ->
                        CommunityPostCard(post)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun CommunityPostCard(post: CommunityPost) {
    val timeStr = remember(post.timestamp) {
        SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
            .format(Date(post.timestamp))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceContainerLowestLight),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(secondaryContainerLight),
                contentAlignment = Alignment.Center
            ) {
                Text("🏋️", fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = post.userName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = onBackgroundLight
                )
                Text(
                    text = "${post.activity} · ${post.minutes} min",
                    fontSize = 13.sp,
                    color = onSurfaceVariantLight
                )
                Text(
                    text = timeStr,
                    fontSize = 11.sp,
                    color = onSurfaceVariantLight
                )
            }
        }
    }
}