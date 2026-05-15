package com.rbh.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rbh.app.ui.components.NPKSlider
import com.rbh.app.utils.SoilReading
import com.rbh.app.utils.getCropThresholds
import com.rbh.app.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun InputCenterScreen(viewModel: AppViewModel) {
    val soil by viewModel.soil.collectAsState()
    val crop by viewModel.selectedCrop.collectAsState()
    val sowingIndex by viewModel.sowingIndex.collectAsState()
    val action by viewModel.sowingAction.collectAsState()
    val scope = rememberCoroutineScope()

    var n by remember(soil) { mutableIntStateOf(soil.npkN) }
    var p by remember(soil) { mutableIntStateOf(soil.npkP) }
    var k by remember(soil) { mutableIntStateOf(soil.npkK) }
    var moisture by remember(soil) { mutableIntStateOf(soil.moisture) }
    var observation by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }

    val thresholds = getCropThresholds(crop)

    fun t(key: String) = viewModel.t(key)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4EFE3))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1B5E20), Color(0xFF2E7D32))))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column {
                Text(t("inputCenter"), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(t("soilTestResults"), fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // NPK Card
            InputCard(title = t("soilTestResults")) {
                NPKSlider(
                    label = t("nLevel"), value = n, onValueChange = { n = it },
                    min = 0, max = 300,
                    optimalMin = thresholds.npkMinN, optimalMax = thresholds.npkMinN + 80
                )
                NPKSlider(
                    label = t("pLevel"), value = p, onValueChange = { p = it },
                    min = 0, max = 200,
                    optimalMin = thresholds.npkMinP, optimalMax = thresholds.npkMinP + 50
                )
                NPKSlider(
                    label = t("kLevel"), value = k, onValueChange = { k = it },
                    min = 0, max = 200,
                    optimalMin = thresholds.npkMinK, optimalMax = thresholds.npkMinK + 50
                )
            }

            // Moisture Card
            InputCard(title = t("moistureLevel")) {
                NPKSlider(
                    label = t("moistureLevel"), value = moisture, onValueChange = { moisture = it },
                    min = 0, max = 60, unit = "%",
                    optimalMin = thresholds.moistureMin, optimalMax = thresholds.moistureMax
                )
                Text(t("idealMoistureRange"), fontSize = 12.sp, color = Color(0xFF6B7280))
            }

            // Observations card
            InputCard(title = t("fieldObservations")) {
                OutlinedTextField(
                    value = observation,
                    onValueChange = { observation = it },
                    placeholder = { Text(t("observationPlaceholder"), color = Color(0xFF9CA3AF)) },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF2E7D32),
                        unfocusedBorderColor = Color(0xFFD6CEB5),
                        focusedTextColor = Color(0xFF1A2E1A),
                        unfocusedTextColor = Color(0xFF1A2E1A)
                    )
                )
            }

            // Save button
            Button(
                onClick = {
                    viewModel.saveSoil(SoilReading(moisture, soil.temperature, n, p, k))
                    viewModel.addHistoryEntry(
                        crop = crop,
                        sowingIndex = sowingIndex,
                        status = action.name.lowercase(),
                        npkN = n, npkP = p, npkK = k,
                        moisture = moisture,
                        observation = observation.trim()
                    )
                    observation = ""
                    saved = true
                    scope.launch {
                        delay(2000)
                        saved = false
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (saved) Color(0xFF16A34A) else Color(0xFF2E7D32)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Icon(
                    imageVector = if (saved) Icons.Filled.Check else Icons.Filled.Save,
                    contentDescription = null, tint = Color.White
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (saved) t("entrySaved") else t("saveEntry"),
                    fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White
                )
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun InputCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD6CEB5))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2E1A))
            content()
        }
    }
}
