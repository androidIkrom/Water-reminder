package com.example.workmanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.workmanager.ui.viewmodel.WaterViewModel

val AccentLightBlue = Color(0xFF81D4FA)

data class DayItem(val name: String, val isSelected: Boolean)
data class FrequencyItem(val label: String, val isSelected: Boolean)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SetReminderScreen(
    onBackClick: () -> Unit = {},
    viewModel: WaterViewModel = hiltViewModel()
) {
    val settings by viewModel.reminderSettings.collectAsState()

    var rangeValue by remember { mutableStateOf(0.2f..0.8f) }
    
    val daysList = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
    var selectedDays by remember { mutableStateOf(setOf("Mo", "We", "Th", "Sa", "Su")) }

    val frequencies = listOf(
        "Every 00:01", "Every 00:30", "Every 01:00", "Every 01:30", "Every 02:00", "Every 03:00"
    )
    var selectedFrequency by remember { mutableStateOf("Every 01:30") }

    LaunchedEffect(settings) {
        settings?.let {
            rangeValue = it.startTimeRange..it.endTimeRange
            selectedDays = it.selectedDays.split(",").filter { it.isNotEmpty() }.toSet()
            selectedFrequency = "Every ${String.format("%02d:%02d", it.frequencyMinutes / 60, it.frequencyMinutes % 60)}"
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundDark
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Set Reminder",
                    color = AccentTeal,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(32.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Column {
                        Text(text = "TIME", color = TextLabelBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(24.dp))
                        RangeSlider(
                            value = rangeValue,
                            onValueChange = { rangeValue = it },
                            modifier = Modifier.fillMaxWidth(),
                            colors = SliderDefaults.colors(
                                activeTrackColor = AccentTeal,
                                inactiveTrackColor = DividerDark,
                                thumbColor = Color.White
                            ),
                            startThumb = { CustomSliderThumb() },
                            endThumb = { CustomSliderThumb() }
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "00:00", color = TextLabelBlue, fontSize = 16.sp)
                            Text(text = "23:59", color = TextLabelBlue, fontSize = 16.sp)
                        }
                    }
                }

                item {
                    Column {
                        Text(text = "DAYS", color = TextLabelBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            daysList.forEach { dayName ->
                                val isSelected = selectedDays.contains(dayName)
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) AccentLightBlue else Color.Transparent)
                                        .border(1.dp, if (isSelected) Color.Transparent else DividerDark, CircleShape)
                                        .clickable {
                                            selectedDays = if (isSelected) selectedDays - dayName else selectedDays + dayName
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = dayName, color = if (isSelected) Color.Black else TextLabelBlue, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }

                item {
                    Column {
                        Text(text = "HOW OFTEN?", color = TextLabelBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            maxItemsInEachRow = 3
                        ) {
                            frequencies.forEach { freq ->
                                val isSelected = selectedFrequency == freq
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(if (isSelected) AccentLightBlue else Color.Transparent)
                                        .border(1.dp, DividerDark, RoundedCornerShape(24.dp))
                                        .clickable { selectedFrequency = freq }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = freq, color = if (isSelected) Color.Black else TextLabelBlue, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val freqParts = selectedFrequency.replace("Every ", "").split(":")
                    val minutes = if (freqParts.size == 2) {
                        freqParts[0].toInt() * 60 + freqParts[1].toInt()
                    } else 90

                    viewModel.saveReminderSettings(
                        days = selectedDays.joinToString(","),
                        frequencyMinutes = minutes,
                        range = rangeValue
                    )
                    onBackClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentLightBlue),
                shape = RoundedCornerShape(32.dp)
            ) {
                Text(text = "Save", color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CustomSliderThumb() {
    Box(modifier = Modifier.size(4.dp, 36.dp).background(AccentLightBlue, RoundedCornerShape(2.dp)))
}
