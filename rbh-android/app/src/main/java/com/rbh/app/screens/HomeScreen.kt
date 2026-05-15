package com.rbh.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rbh.app.ui.components.*
import com.rbh.app.utils.SowingAction
import com.rbh.app.viewmodel.AppViewModel

@Composable
fun HomeScreen(viewModel: AppViewModel) {
    val lang by viewModel.lang.collectAsState()
    val name by viewModel.farmerName.collectAsState()
    val soil by viewModel.soil.collectAsState()
    val sowingIndex by viewModel.sowingIndex.collectAsState()
    val action by viewModel.sowingAction.collectAsState()
    val cropLabel by viewModel.cropLabel.collectAsState()

    fun t(k: String) = viewModel.t(k)

    val actionLabel = when (action) {
        SowingAction.GO -> t("goSow")
        SowingAction.WAIT -> t("waitSow")
        SowingAction.CAUTION -> t("cautionSow")
    }
    val actionDesc = when (action) {
        SowingAction.GO -> t("goDesc")
        SowingAction.WAIT -> t("waitDesc")
        SowingAction.CAUTION -> t("cautionDesc")
    }

    val moistureStatus = when {
        soil.moisture in 15..25 -> StatStatus.GOOD
        soil.moisture < 10 || soil.moisture > 35 -> StatStatus.POOR
        else -> StatStatus.MODERATE
    }
    val tempStatus = when {
        soil.temperature in 20..30 -> StatStatus.GOOD
        soil.temperature < 15 || soil.temperature > 36 -> StatStatus.POOR
        else -> StatStatus.MODERATE
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4EFE3))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Green header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1B5E20), Color(0xFF2E7D32))))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${t("goodMorning")}, $name",
                        fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White
                    )
                    Text(
                        text = "${t("yourCrop")}: $cropLabel",
                        fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f)
                    )
                }
                IconButton(
                    onClick = { viewModel.refreshSoil() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = t("refreshData"), tint = Color.White)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Gauge card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD6CEB5))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(t("sowingIndex"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2E1A))
                    SowingIndexGauge(
                        index = sowingIndex,
                        action = action,
                        badgeLabel = when (action) {
                            SowingAction.GO -> "GO"
                            SowingAction.WAIT -> "WAIT"
                            SowingAction.CAUTION -> "CAUTION"
                        }
                    )
                }
            }

            // Action badge
            ActionBadge(action = action, label = actionLabel, description = actionDesc)

            // Soil stat cards
            Text(t("soilHealth"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2E1A))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    icon = Icons.Filled.WaterDrop,
                    label = t("moisture"),
                    value = "${soil.moisture}",
                    unit = "%",
                    status = moistureStatus,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Filled.Thermostat,
                    label = t("temperature"),
                    value = "${soil.temperature}",
                    unit = "°C",
                    status = tempStatus,
                    modifier = Modifier.weight(1f)
                )
            }

            // NPK
            Text(t("npkSummary"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2E1A))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    icon = Icons.Filled.Science,
                    label = "N",
                    value = "${soil.npkN}",
                    unit = "kg/ha",
                    status = if (soil.npkN >= 100) StatStatus.GOOD else if (soil.npkN >= 60) StatStatus.MODERATE else StatStatus.POOR,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Filled.BarChart,
                    label = "P",
                    value = "${soil.npkP}",
                    unit = "kg/ha",
                    status = if (soil.npkP >= 50) StatStatus.GOOD else if (soil.npkP >= 30) StatStatus.MODERATE else StatStatus.POOR,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Filled.TrendingUp,
                    label = "K",
                    value = "${soil.npkK}",
                    unit = "kg/ha",
                    status = if (soil.npkK >= 60) StatStatus.GOOD else if (soil.npkK >= 40) StatStatus.MODERATE else StatStatus.POOR,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}
