package com.example.workmanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.workmanager.ui.theme.WorkManagerTheme
import com.example.workmanager.ui.viewmodel.WaterViewModel
import com.example.workmanager.data.local.dao.DayStat

@Composable
fun ChartScreen(
    viewModel: WaterViewModel = hiltViewModel()
) {
    val weeklyStats by viewModel.weeklyStats.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(), color = Color(0xFF04141A)
    ) {
        LazyColumn(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Chart",
                        color = Color(0xFF1CB1C6),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = Color(0xFF45A6B4).copy(alpha = 0.7f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Last 7 Days",
                        color = Color(0xFF1CB1C6),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF45A6B4).copy(alpha = 0.7f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                BarChartComponent(weeklyStats)
            }

        }
    }
}

@Composable
fun BarChartComponent(data: List<DayStat>) {
    val maxValue = (data.maxOfOrNull { it.totalAmount } ?: 3000).coerceAtLeast(1000)
    val yLabels = listOf(
        "$maxValue", 
        "${(maxValue * 0.75).toInt()}", 
        "${(maxValue * 0.5).toInt()}", 
        "${(maxValue * 0.25).toInt()}", 
        "0"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End
        ) {
            yLabels.forEach { label ->
                Text(
                    text = label,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(Color(0xFF1A3038))
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 1.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Bottom
                ) {
                    data.forEach { item ->
                        val barHeight = (item.totalAmount.toFloat() / maxValue).coerceIn(0.01f, 1f)
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .fillMaxHeight(barHeight)
                                .clip(
                                    RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                                )
                                .background(Color(0xFF1CB1C6))
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFF1A3038))
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround
            ) {
                data.forEach { item ->
                    val label = item.day.takeLast(2)
                    Text(
                        text = label, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp
                    )
                }
            }
        }

    }

}
