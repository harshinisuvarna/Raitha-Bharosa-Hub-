package com.rbh.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rbh.app.utils.CROPS
import com.rbh.app.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(viewModel: AppViewModel, onReset: () -> Unit) {
    val lang by viewModel.lang.collectAsState()
    val name by viewModel.farmerName.collectAsState()
    val crop by viewModel.selectedCrop.collectAsState()

    var editName by remember(name) { mutableStateOf(name) }
    var editCrop by remember(crop) { mutableStateOf(crop) }
    var saved by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun t(k: String) = viewModel.t(k)

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(t("resetOnboarding")) },
            text = { Text("This will clear your profile and restart setup.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetOnboarding()
                    showResetDialog = false
                    onReset()
                }) { Text(t("resetOnboarding"), color = Color(0xFFDC2626)) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }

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
                Text(t("settings"), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(t("settingsSub"), fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Language
            SettingsCard(title = t("language")) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("en" to "English", "kn" to "ಕನ್ನಡ").forEach { (l, label) ->
                        val isSelected = lang == l
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(0xFF2E7D32) else Color(0xFFE8F5E9))
                                .border(1.5.dp, if (isSelected) Color(0xFF2E7D32) else Color(0xFFD6CEB5), RoundedCornerShape(12.dp))
                                .clickable { viewModel.setLang(l) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else Color(0xFF1A2E1A)
                            )
                        }
                    }
                }
            }

            // Profile name
            SettingsCard(title = t("settingsSub")) {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    placeholder = { Text(t("namePlaceholder"), color = Color(0xFF9CA3AF)) },
                    label = { Text(t("enterName")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF2E7D32),
                        unfocusedBorderColor = Color(0xFFD6CEB5)
                    )
                )
            }

            // Crop grid
            SettingsCard(title = t("selectCrop")) {
                val chunked = CROPS.chunked(3)
                chunked.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { c ->
                            val isSelected = editCrop == c.key
                            val label = if (lang == "kn") c.nameKn else c.nameEn
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFF2E7D32) else Color(0xFFE8F5E9))
                                    .border(1.5.dp, if (isSelected) Color(0xFF2E7D32) else Color(0xFFD6CEB5), RoundedCornerShape(12.dp))
                                    .clickable { editCrop = c.key }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) Color.White else Color(0xFF1A2E1A)
                                )
                            }
                        }
                        repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // Save button
            Button(
                onClick = {
                    if (editName.isNotBlank()) {
                        viewModel.saveProfile(editName.trim(), editCrop)
                        saved = true
                        scope.launch { delay(2000); saved = false }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (saved) Color(0xFF16A34A) else Color(0xFF2E7D32)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Icon(if (saved) Icons.Filled.Check else Icons.Filled.Save, null, tint = Color.White)
                Spacer(Modifier.width(10.dp))
                Text(
                    if (saved) t("profileSaved") else t("saveProfile"),
                    fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White
                )
            }

            // Reset
            OutlinedButton(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFDC2626)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(t("resetOnboarding"), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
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
