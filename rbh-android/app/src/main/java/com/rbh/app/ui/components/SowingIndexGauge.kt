package com.rbh.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rbh.app.utils.SowingAction

@Composable
fun SowingIndexGauge(
    index: Int,
    action: SowingAction,
    badgeLabel: String,
    modifier: Modifier = Modifier
) {
    val actionColor = when (action) {
        SowingAction.GO -> Color(0xFF16A34A)
        SowingAction.WAIT -> Color(0xFFDC2626)
        SowingAction.CAUTION -> Color(0xFFD97706)
    }
    val trackColor = Color(0xFFD6CEB5)
    val sweepAngle = 240f
    val startAngle = 150f
    val fillSweep = (index / 100f) * sweepAngle

    Box(
        modifier = modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 20.dp.toPx()
            val radius = size.minDimension / 2 - strokeWidth / 2

            // Track arc
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                topLeft = androidx.compose.ui.geometry.Offset(
                    (size.width - radius * 2) / 2,
                    (size.height - radius * 2) / 2
                )
            )
            // Fill arc
            if (fillSweep > 0f) {
                drawArc(
                    color = actionColor,
                    startAngle = startAngle,
                    sweepAngle = fillSweep,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    topLeft = androidx.compose.ui.geometry.Offset(
                        (size.width - radius * 2) / 2,
                        (size.height - radius * 2) / 2
                    )
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$index",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = actionColor,
                lineHeight = 52.sp
            )
            Text(text = "/ 100", fontSize = 14.sp, color = Color(0xFF6B7280))
            Box(
                modifier = Modifier
                    .background(actionColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badgeLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = actionColor
                )
            }
        }
    }
}
