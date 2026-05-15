package com.rbh.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rbh.app.ui.components.KrishiDayCard
import com.rbh.app.utils.SowingAction
import com.rbh.app.utils.generateKrishiCalendar
import com.rbh.app.utils.getCropThresholds
import com.rbh.app.viewmodel.AppViewModel

@Composable
fun CalendarScreen(viewModel: AppViewModel) {
    val lang by viewModel.lang.collectAsState()
    val crop by viewModel.selectedCrop.collectAsState()

    val thresholds = remember(crop) { getCropThresholds(crop) }
    val calendarDays = remember(lang, crop) { generateKrishiCalendar(lang, thresholds) }

    val goCount = calendarDays.count { it.actionColor == SowingAction.GO }
    val cautionCount = calendarDays.count { it.actionColor == SowingAction.CAUTION }
    val waitCount = calendarDays.count { it.actionColor == SowingAction.WAIT }

    fun t(k: String) = viewModel.t(k)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4EFE3))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1B5E20), Color(0xFF2E7D32))))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column {
                Text(t("calendar"), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(t("sevenDayPlan"), fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Summary pills
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryPill(count = goCount, label = "Go", bg = Color(0xFFDCFCE7), textColor = Color(0xFF16A34A), modifier = Modifier.weight(1f))
                    SummaryPill(count = cautionCount, label = "Caution", bg = Color(0xFFFEF3C7), textColor = Color(0xFFD97706), modifier = Modifier.weight(1f))
                    SummaryPill(count = waitCount, label = "Wait", bg = Color(0xFFFEE2E2), textColor = Color(0xFFDC2626), modifier = Modifier.weight(1f))
                }
            }

            // Horizontal scroll of day cards
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(calendarDays.size) { idx ->
                        KrishiDayCard(day = calendarDays[idx], isToday = idx == 0)
                    }
                }
            }

            // Detail list header
            item {
                Text(t("sevenDayPlan"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2E1A))
            }

            // Detail rows
            items(calendarDays) { day ->
                val dotColor = when (day.actionColor) {
                    SowingAction.GO -> Color(0xFF16A34A)
                    SowingAction.WAIT -> Color(0xFFDC2626)
                    SowingAction.CAUTION -> Color(0xFFD97706)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFD6CEB5), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(dotColor, CircleShape)
                            .offset(y = 4.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(day.dayLabel, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2E1A))
                            Text("${day.temp}°C · ${day.rainChance}% rain", fontSize = 12.sp, color = Color(0xFF6B7280))
                        }
                        Text(day.description, fontSize = 13.sp, color = Color(0xFF6B7280), lineHeight = 18.sp)
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun SummaryPill(count: Int, label: String, bg: Color, textColor: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(bg, RoundedCornerShape(12.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text("$count", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textColor)
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = textColor)
    }
}
