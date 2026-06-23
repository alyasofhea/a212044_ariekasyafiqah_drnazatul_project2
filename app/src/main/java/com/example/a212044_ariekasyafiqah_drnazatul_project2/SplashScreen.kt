package com.example.a212044_ariekasyafiqah_drnazatul_project2

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.backgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onBackgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onSurfaceVariantLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.secondaryContainerLight
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {

    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        alpha.animateTo(1f, animationSpec = tween(300))
        textAlpha.animateTo(1f, animationSpec = tween(400))
        delay(200)
        taglineAlpha.animateTo(1f, animationSpec = tween(400))
        delay(1000)
        navController.navigate("home") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(primaryContainerLight, secondaryContainerLight, backgroundLight)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative rings
        Box(
            modifier = Modifier
                .size(320.dp)
                .clip(CircleShape)
                .background(primaryLight.copy(alpha = 0.07f))
                .align(Alignment.Center)
        )
        Box(
            modifier = Modifier
                .size(210.dp)
                .clip(CircleShape)
                .background(primaryLight.copy(alpha = 0.1f))
                .align(Alignment.Center)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo circle
            Box(
                modifier = Modifier
                    .scale(scale.value)
                    .alpha(alpha.value)
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(primaryLight, primaryContainerLight))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🐾", fontSize = 60.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App name
            Text(
                text = "PawLife",
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                color = onBackgroundLight,
                modifier = Modifier.alpha(textAlpha.value),
                letterSpacing = (-1.5).sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your healthy habits companion 💖",
                fontSize = 14.sp,
                color = onSurfaceVariantLight,
                modifier = Modifier.alpha(taglineAlpha.value)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // SDG badge
            Box(
                modifier = Modifier
                    .alpha(taglineAlpha.value)
                    .clip(CircleShape)
                    .background(primaryLight.copy(alpha = 0.15f))
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "🌱 SDG 3 · Good Health & Well-being",
                    fontSize = 12.sp,
                    color = onBackgroundLight,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}