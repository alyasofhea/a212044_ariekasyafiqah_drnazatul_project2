package com.example.a212044_ariekasyafiqah_drnazatul_project2

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun WeatherScreen(navController: NavController, viewModel: MainViewModel) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var locationStatus by remember { mutableStateOf("") }
    var isLocating by remember { mutableStateOf(false) }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            isLocating = true
            locationStatus = "Getting your location..."
            scope.launch {
                try {
                    val latLng = LocationHelper.getCurrentLocation(context)
                    locationStatus = "📍 ${"%.4f".format(latLng.lat)}, ${"%.4f".format(latLng.lon)}"
                    viewModel.updateLocation(latLng)
                } catch (e: Exception) {
                    locationStatus = "Could not get location"
                    viewModel.fetchWeather()
                } finally {
                    isLocating = false
                }
            }
        } else {
            locationStatus = "Permission denied — using default location"
            viewModel.fetchWeather()
        }
    }

    // Auto fetch on first load
    LaunchedEffect(Unit) {
        viewModel.fetchWeather()
    }

    val state = viewModel.weatherState.value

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
                    text = "Outdoor Conditions 🌤️",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight
                )
                Text(
                    text = "Plan your workout safely",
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

                // GPS button
                Button(
                    onClick = {
                        val fineGranted = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val coarseGranted = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                        if (fineGranted || coarseGranted) {
                            isLocating = true
                            locationStatus = "Getting your location..."
                            scope.launch {
                                try {
                                    val latLng = LocationHelper.getCurrentLocation(context)
                                    locationStatus = "📍 ${"%.4f".format(latLng.lat)}, ${"%.4f".format(latLng.lon)}"
                                    viewModel.updateLocation(latLng)
                                } catch (e: Exception) {
                                    locationStatus = "Could not get location"
                                } finally {
                                    isLocating = false
                                }
                            }
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryLight),
                    enabled = !isLocating
                ) {
                    if (isLocating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = onPrimaryLight,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Locating...", fontWeight = FontWeight.Bold)
                    } else {
                        Text("📍  Use My Location", fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 6.dp))
                    }
                }

                if (locationStatus.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = locationStatus,
                        fontSize = 12.sp,
                        color = onSurfaceVariantLight
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (state) {
                    is WeatherUiState.Loading -> {
                        Spacer(modifier = Modifier.height(60.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = primaryLight)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Fetching live weather data...",
                                color = onSurfaceVariantLight,
                                fontSize = 14.sp
                            )
                        }
                    }

                    is WeatherUiState.Error -> {
                        Spacer(modifier = Modifier.height(40.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("⚠️", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                state.message,
                                color = onSurfaceVariantLight,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.fetchWeather() },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = primaryLight)
                            ) {
                                Text("Retry")
                            }
                        }
                    }

                    is WeatherUiState.Success -> {
                        val weather = state.data.current
                        val uvMax = state.data.daily.uv_index_max.firstOrNull() ?: weather.uv_index

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = primaryContainerLight),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = weatherEmoji(weather.weather_code), fontSize = 64.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${"%.1f".format(weather.temperature_2m)}°C",
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = onBackgroundLight
                                )
                                Text(
                                    text = weatherDescription(weather.weather_code),
                                    fontSize = 16.sp,
                                    color = onSurfaceVariantLight
                                )
                                Text(
                                    text = if (viewModel.lastLocation.value != null)
                                        "📍 ${"%.4f".format(viewModel.lastLocation.value!!.lat)}, ${"%.4f".format(viewModel.lastLocation.value!!.lon)}"
                                    else "📍 Kuala Lumpur, MY",
                                    fontSize = 13.sp,
                                    color = onSurfaceVariantLight
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            WeatherStatCard(
                                modifier = Modifier.weight(1f),
                                emoji = "💧",
                                label = "Humidity",
                                value = "${weather.relative_humidity_2m}%"
                            )
                            WeatherStatCard(
                                modifier = Modifier.weight(1f),
                                emoji = "💨",
                                label = "Wind",
                                value = "${"%.1f".format(weather.wind_speed_10m)} km/h"
                            )
                            WeatherStatCard(
                                modifier = Modifier.weight(1f),
                                emoji = "☀️",
                                label = "UV Index",
                                value = "${"%.1f".format(uvMax)}"
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        val advice = workoutAdvice(weather.temperature_2m, uvMax, weather.weather_code)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = secondaryContainerLight),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(text = advice.emoji, fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = advice.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = onBackgroundLight
                                    )
                                    Text(
                                        text = advice.body,
                                        fontSize = 13.sp,
                                        color = onSurfaceVariantLight
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = { viewModel.fetchWeather(viewModel.lastLocation.value) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("🔄  Refresh", color = primaryLight)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
// ── Helper composable ─────────────────────────────────────────────────────────

@Composable
fun WeatherStatCard(modifier: Modifier, emoji: String, label: String, value: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceContainerLowestLight),
        elevation = CardDefaults.cardElevation(2.dp)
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

// ── Helper data & functions ───────────────────────────────────────────────────

private data class WorkoutAdvice(val emoji: String, val title: String, val body: String)

private fun workoutAdvice(temp: Float, uv: Float, code: Int): WorkoutAdvice {
    return when {
        code in 61..99 -> WorkoutAdvice(
            "🏠", "Stay indoors today",
            "Rain or storms detected. Great day for an indoor workout or yoga!"
        )
        uv >= 8f -> WorkoutAdvice(
            "🧴", "High UV — be cautious",
            "UV index is very high. Workout early morning or after 4 PM, wear sunscreen."
        )
        temp >= 35f -> WorkoutAdvice(
            "🥵", "Heat warning",
            "Very hot outside. Stay hydrated and prefer shaded or indoor activities."
        )
        temp <= 18f -> WorkoutAdvice(
            "🧥", "Cool weather — warm up well",
            "Great for running! Do a longer warm-up to protect your muscles."
        )
        else -> WorkoutAdvice(
            "🏃", "Great conditions for outdoor workout!",
            "Weather looks good. Stay hydrated and enjoy your session outside!"
        )
    }
}

private fun weatherEmoji(code: Int): String = when (code) {
    0 -> "☀️"
    1, 2, 3 -> "⛅"
    45, 48 -> "🌫️"
    51, 53, 55, 61, 63, 65 -> "🌧️"
    71, 73, 75 -> "❄️"
    80, 81, 82 -> "🌦️"
    95, 96, 99 -> "⛈️"
    else -> "🌤️"
}

private fun weatherDescription(code: Int): String = when (code) {
    0 -> "Clear sky"
    1, 2, 3 -> "Partly cloudy"
    45, 48 -> "Foggy"
    51, 53, 55 -> "Drizzle"
    61, 63, 65 -> "Rainy"
    71, 73, 75 -> "Snowy"
    80, 81, 82 -> "Rain showers"
    95, 96, 99 -> "Thunderstorm"
    else -> "Cloudy"
}