package com.rbh.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class StatStatus { GOOD, MODERATE, POOR }

@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    unit: String = "",
    status: StatStatus = StatStatus.MODERATE,
    modifier: Modifier = Modifier
) {
    val statusColor = when (status) {
        StatStatus.GOOD -> Color(0xFF16A34A)
        StatStatus.POOR -> Color(0xFFDC2626)
        StatStatus.MODERATE -> Color(0xFFD97706)
    }

    Column(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFD6CEB5), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(statusColor.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = statusColor, modifier = Modifier.size(18.dp))
        }
        Text(text = label, fontSize = 12.sp, color = Color(0xFF6B7280))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A2E1A))
            if (unit.isNotEmpty()) {
                Text(text = unit, fontSize = 12.sp, color = Color(0xFF6B7280))
            }
        }
    }
}
