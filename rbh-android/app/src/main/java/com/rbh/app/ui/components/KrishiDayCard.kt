package com.rbh.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.rbh.app.utils.DayAction
import com.rbh.app.utils.SowingAction
import com.rbh.app.utils.WeatherDay

@Composable
fun KrishiDayCard(day: WeatherDay, isToday: Boolean, modifier: Modifier = Modifier) {
    val (bgColor, textColor, borderColor) = when (day.actionColor) {
        SowingAction.GO -> Triple(Color(0xFFDCFCE7), Color(0xFF16A34A), Color(0xFF86EFAC))
        SowingAction.WAIT -> Triple(Color(0xFFFEE2E2), Color(0xFFDC2626), Color(0xFFFCA5A5))
        SowingAction.CAUTION -> Triple(Color(0xFFFEF3C7), Color(0xFFD97706), Color(0xFFFCD34D))
    }
    val icon = when (day.action) {
        DayAction.SOW -> Icons.Filled.WbSunny
        DayAction.FERTILIZE -> Icons.Filled.WaterDrop
        DayAction.IRRIGATE -> Icons.Filled.Opacity
        DayAction.MONITOR -> Icons.Filled.Visibility
        DayAction.REST -> Icons.Filled.Bedtime
        DayAction.RAIN -> Icons.Filled.Umbrella
    }

    Column(
        modifier = modifier
            .width(148.dp)
            .background(bgColor, RoundedCornerShape(12.dp))
            .border(
                width = if (isToday) 2.dp else 1.5.dp,
                color = if (isToday) textColor else borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isToday) "★ ${day.dayLabel}" else day.dayLabel,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(textColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
        Text(text = "${day.temp}°C", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A2E1A))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Filled.Umbrella, contentDescription = null, tint = Color(0xFF6B7280), modifier = Modifier.size(12.dp))
            Text(text = "${day.rainChance}%", fontSize = 12.sp, color = Color(0xFF6B7280))
        }
        Text(text = day.description, fontSize = 12.sp, color = Color(0xFF1A2E1A), lineHeight = 16.sp, maxLines = 2)
    }
}
