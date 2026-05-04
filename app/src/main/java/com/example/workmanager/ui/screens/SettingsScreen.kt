package com.example.workmanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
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

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    viewModel: WaterViewModel = hiltViewModel(),
    isFirstRun: Boolean = false
) {
    val settings by viewModel.userSettings.collectAsState()

    var bedTime by remember { mutableStateOf("22:00") }
    var wakeTime by remember { mutableStateOf("07:00") }
    var weight by remember { mutableStateOf("70") }
    var height by remember { mutableStateOf("175") }
    var age by remember { mutableStateOf("25") }

    LaunchedEffect(settings) {
        settings?.let {
            bedTime = it.bedTime
            wakeTime = it.wakeTime
            weight = it.weight.toString()
            height = it.height.toString()
            age = it.age.toString()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF04141A)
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
                if (!isFirstRun) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = Color(0xFF1CB1C6),
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { onBackClick() }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                
                Text(
                    text = "Settings",
                    color = Color(0xFF1CB1C6),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    SettingInputField(label = "Bed Time", value = bedTime, onValueChange = { bedTime = it })
                }
                item {
                    SettingInputField(label = "Wake Time", value = wakeTime, onValueChange = { wakeTime = it })
                }
                item {
                    SettingInputField(label = "Weight kg", value = weight, onValueChange = { weight = it })
                }
                item {
                    SettingInputField(label = "Height sm", value = height, onValueChange = { height = it })
                }
                item {
                    SettingInputField(label = "Age", value = age, onValueChange = { age = it })
                }
            }

            Button(
                onClick = {
                    viewModel.saveUserSettings(
                        age = age.toIntOrNull() ?: 0,
                        weight = weight.toFloatOrNull() ?: 0f,
                        height = height.toFloatOrNull() ?: 0f,
                        bedTime = bedTime,
                        wakeTime = wakeTime
                    )
                    onSaveClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF81D4FA)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(
                    text = "Save Settings",
                    color = Color.Black,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SettingInputField(label: String, value: String, onValueChange: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0B1D24))
            .border(1.dp, Color(0xFF1CB1C6), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(text = label, color = Color(0xFF45A6B4), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 16.sp),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        )
    }
}
