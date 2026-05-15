package com.rbh.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NPKSlider(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    min: Int = 0,
    max: Int = 300,
    unit: String = "kg/ha",
    optimalMin: Int = 80,
    optimalMax: Int = 180
) {
    val status = when {
        value < optimalMin -> "low"
        value > optimalMax -> "high"
        else -> "optimal"
    }
    val statusColor = when (status) {
        "low" -> Color(0xFFD97706)
        "high" -> Color(0xFFDC2626)
        else -> Color(0xFF16A34A)
    }
    val statusLabel = when (status) {
        "low" -> "Low"
        "high" -> "High"
        else -> "Optimal"
    }
    val fillFraction = ((value - min).toFloat() / (max - min)).coerceIn(0f, 1f)
    val optStartFrac = ((optimalMin - min).toFloat() / (max - min)).coerceIn(0f, 1f)
    val optWidthFrac = ((optimalMax - optimalMin).toFloat() / (max - min)).coerceIn(0f, 1f - optStartFrac)
    val step = maxOf(1, (max - min) / 50)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2E1A))
            Box(
                modifier = Modifier
                    .background(statusColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(text = statusLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = statusColor)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = { onValueChange(maxOf(min, value - step)) },
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFD6CEB5), RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = Color(0xFF2E7D32))
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var textValue by remember(value) { mutableStateOf(value.toString()) }
                BasicTextField(
                    value = textValue,
                    onValueChange = {
                        textValue = it
                        it.toIntOrNull()?.let { n -> onValueChange(n.coerceIn(min, max)) }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        textAlign = TextAlign.Center
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFD6CEB5), RoundedCornerShape(12.dp))
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                )
                Text(text = unit, fontSize = 11.sp, color = Color(0xFF6B7280))
            }

            IconButton(
                onClick = { onValueChange(minOf(max, value + step)) },
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFD6CEB5), RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Increase", tint = Color(0xFF2E7D32))
            }
        }

        // Track bar
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFD6CEB5))
        ) {
            val totalWidth = maxWidth
            // Optimal zone
            Box(
                modifier = Modifier
                    .width(totalWidth * optWidthFrac)
                    .fillMaxHeight()
                    .offset(x = totalWidth * optStartFrac)
                    .background(Color(0xFF16A34A).copy(alpha = 0.2f))
            )
            // Fill
            Box(
                modifier = Modifier
                    .width(totalWidth * fillFraction)
                    .fillMaxHeight()
                    .background(statusColor, RoundedCornerShape(4.dp))
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$min", fontSize = 11.sp, color = Color(0xFF6B7280))
            Text("Optimal: $optimalMin–$optimalMax", fontSize = 11.sp, color = Color(0xFF16A34A))
            Text("$max", fontSize = 11.sp, color = Color(0xFF6B7280))
        }
    }
}
