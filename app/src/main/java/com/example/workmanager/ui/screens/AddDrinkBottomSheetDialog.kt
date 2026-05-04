package com.example.workmanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.workmanager.ui.theme.WorkManagerTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddDrinkSheet(
    onDismiss: () -> Unit,
    onAddClick: (size: String, beverage: String) -> Unit
) {
    val sizes = listOf("100ml", "125 ml", "200 ml", "250 ml", "330 ml", "500 ml")
    val beverages = listOf("Water", "Tea", "Coffee", "Juice", "Soda", "Wine", "Energy")
    var selectedSize by remember { mutableStateOf("100 ml") }
    var selectedBeverage by remember { mutableStateOf("Water") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF04141A),
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Add Drink",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFF1CB1C6),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(imageVector = Icons.Default.Close, null, tint = Color(0xFF1CB1C6))
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "SIZE",
                color = Color(0xFF45A6B4),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(
                Modifier.height(16.dp)
            )
            FlowRow(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                sizes.forEach {
                    size ->
                    SelectableChip(label = size,
                        isSelected = selectedSize == size,
                        onClick = { selectedSize = size})
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(text = "BEVERAGE",
                color = Color(0xFF45A6B4),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                beverages.forEach {
                    beverage ->
                    SelectableChip(
                        beverage,
                        isSelected = selectedBeverage == beverage,
                        onClick = {selectedBeverage = beverage}
                    )
                }
            }
            Spacer(Modifier.height(40.dp))
            Button(
                onClick = {onAddClick(selectedSize,selectedBeverage)},
                modifier = Modifier.fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF81D4FA))
            ) {
                Text("Add",
                    color = Color.Black,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                    )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun SelectableChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Transparent)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFF81D4FA) else Color(0xFF1A3038),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color(0xFF81D4FA) else Color(0xFF45A6B4),
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
@Preview
fun BottomSheetPreview(){
    WorkManagerTheme {
        AddDrinkSheet({}){
            size, beverage ->
            println("Size: $size, Beverage: $beverage")
        }
    }
}