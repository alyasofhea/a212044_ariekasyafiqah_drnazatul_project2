package com.example.a212044_ariekasyafiqah_drnazatul_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.backgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onBackgroundLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.onSurfaceVariantLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryContainerLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.primaryLight
import com.example.a212044_ariekasyafiqah_drnazatul_project2.ui.theme.surfaceContainerHighestLight
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun SleepDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    var sliderValue by remember { mutableStateOf(viewModel.getTodaySleep()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = backgroundLight)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "😴", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Sleep Tracker",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackgroundLight
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Today's sleep
                Text(
                    text = "Tonight's Sleep",
                    fontSize = 14.sp,
                    color = onSurfaceVariantLight
                )
                Text(
                    text = "${"%.1f".format(sliderValue)} hours",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryLight
                )

                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 0f..12f,
                    steps = 23,
                    colors = SliderDefaults.colors(
                        thumbColor = primaryLight,
                        activeTrackColor = primaryLight
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("0h", fontSize = 12.sp, color = onSurfaceVariantLight)
                    Text("12h", fontSize = 12.sp, color = onSurfaceVariantLight)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Weekly view
                if (viewModel.sleepEntries.isNotEmpty()) {
                    Text(
                        text = "This Week",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackgroundLight,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val today = LocalDate.now()
                    val weekDays = (6 downTo 0).map { today.minusDays(it.toLong()) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDays.forEach { date ->
                            val entry = viewModel.sleepEntries.firstOrNull { it.date == date }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = date.dayOfWeek.getDisplayName(
                                        TextStyle.NARROW, Locale.getDefault()
                                    ),
                                    fontSize = 11.sp,
                                    color = onSurfaceVariantLight
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(
                                            if (entry != null) primaryContainerLight
                                            else surfaceContainerHighestLight,
                                            RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (entry != null)
                                            "${"%.0f".format(entry.hours)}h"
                                        else "-",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry != null) primaryLight
                                        else onSurfaceVariantLight
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            viewModel.addSleep(sliderValue)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryLight
                        )
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}