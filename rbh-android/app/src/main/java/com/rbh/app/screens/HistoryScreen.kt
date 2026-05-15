package com.rbh.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rbh.app.data.entity.HistoryEntity
import com.rbh.app.utils.getCropLabel
import com.rbh.app.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(viewModel: AppViewModel) {
    val history by viewModel.history.collectAsState()
    val lang by viewModel.lang.collectAsState()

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
                Text(t("history"), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(t("seasonLog"), fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
            }
        }

        if (history.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.History, contentDescription = null,
                    tint = Color(0xFF9CA3AF), modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(t("noHistory"), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2E1A))
                Spacer(Modifier.height(8.dp))
                Text(
                    t("noHistoryDesc"), fontSize = 14.sp, color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(history, key = { it.id }) { entry ->
                    HistoryCard(
                        entry = entry,
                        lang = lang,
                        onDelete = { viewModel.deleteHistoryEntry(entry.id) }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun HistoryCard(entry: HistoryEntity, lang: String, onDelete: () -> Unit) {
    val (statusColor, statusBg, statusLabel) = when (entry.status) {
        "go" -> Triple(Color(0xFF16A34A), Color(0xFFDCFCE7), "Go")
        "wait" -> Triple(Color(0xFFDC2626), Color(0xFFFEE2E2), "Wait")
        else -> Triple(Color(0xFFD97706), Color(0xFFFEF3C7), "Caution")
    }

    val cropName = getCropLabel(entry.crop, lang)
    val fmt = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    val dateStr = fmt.format(Date(entry.date))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFD6CEB5), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(statusBg, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(statusLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = statusColor)
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFF9CA3AF), modifier = Modifier.size(18.dp))
            }
        }

        // Middle: index + info
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("${entry.sowingIndex}", fontSize = 44.sp, fontWeight = FontWeight.Bold, color = statusColor, lineHeight = 48.sp)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(cropName, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2E1A))
                Text(dateStr, fontSize = 12.sp, color = Color(0xFF6B7280))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("N:${entry.npkN}", "P:${entry.npkP}", "K:${entry.npkK}", "M:${entry.moisture}%").forEach {
                        Text(it, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF6B7280))
                    }
                }
            }
        }

        // Observation
        if (entry.observation.isNotBlank()) {
            Divider(color = Color(0xFFD6CEB5))
            Text(entry.observation, fontSize = 13.sp, color = Color(0xFF6B7280), lineHeight = 18.sp)
        }
    }
}
