package com.rbh.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rbh.app.utils.SowingAction

@Composable
fun ActionBadge(
    action: SowingAction,
    label: String,
    description: String,
    modifier: Modifier = Modifier
) {
    val (color, bgColor, borderColor, icon) = when (action) {
        SowingAction.GO -> Quad(
            Color(0xFF16A34A), Color(0xFFDCFCE7), Color(0xFF86EFAC), Icons.Filled.CheckCircle
        )
        SowingAction.WAIT -> Quad(
            Color(0xFFDC2626), Color(0xFFFEE2E2), Color(0xFFFCA5A5), Icons.Filled.Cancel
        )
        SowingAction.CAUTION -> Quad(
            Color(0xFFD97706), Color(0xFFFEF3C7), Color(0xFFFCD34D), Icons.Filled.Warning
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(12.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = description, fontSize = 14.sp, color = Color(0xFF6B7280), lineHeight = 20.sp)
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
