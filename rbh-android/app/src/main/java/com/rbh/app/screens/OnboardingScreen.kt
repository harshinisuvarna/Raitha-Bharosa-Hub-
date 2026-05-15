package com.rbh.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rbh.app.utils.CROPS
import com.rbh.app.viewmodel.AppViewModel

@Composable
fun OnboardingScreen(viewModel: AppViewModel, onComplete: () -> Unit) {
    var selectedLang by remember { mutableStateOf("en") }
    var name by remember { mutableStateOf("") }
    var selectedCrop by remember { mutableStateOf("") }

    fun t(key: String) = com.rbh.app.utils.Translations.get(selectedLang, key)

    val canContinue = name.trim().isNotEmpty() && selectedCrop.isNotEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1B5E20), Color(0xFF2E7D32), Color(0xFF388E3C))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.WbSunny,
                        contentDescription = null,
                        tint = Color(0xFFF9C74F),
                        modifier = Modifier.size(40.dp)
                    )
                }
                Text(t("welcome"), fontSize = 16.sp, color = Color.White.copy(alpha = 0.8f))
                Text(
                    t("appName"), fontSize = 28.sp, fontWeight = FontWeight.Bold,
                    color = Color.White, textAlign = TextAlign.Center
                )
                Text(
                    t("appTagline"), fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.65f), textAlign = TextAlign.Center
                )
            }

            // Language selection
            SectionCard {
                Text(t("selectLanguage"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.8f))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("en" to "English", "kn" to "ಕನ್ನಡ").forEach { (lang, label) ->
                        val isSelected = selectedLang == lang
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Color(0xFF2E7D32) else Color.White.copy(alpha = 0.1f))
                                .border(1.5.dp, if (isSelected) Color(0xFF16A34A) else Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                .clickable { selectedLang = lang }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }
            }

            // Name input
            SectionCard {
                Text(t("enterName"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.8f))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text(t("namePlaceholder"), color = Color.White.copy(alpha = 0.4f)) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF16A34A),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        cursorColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Crop grid
            SectionCard {
                Text(t("selectCrop"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.8f))
                val chunked = CROPS.chunked(3)
                chunked.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { crop ->
                            val isSelected = selectedCrop == crop.key
                            val label = if (selectedLang == "kn") crop.nameKn else crop.nameEn
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFF2E7D32) else Color.White.copy(alpha = 0.1f))
                                    .border(1.5.dp, if (isSelected) Color(0xFF16A34A) else Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .clickable { selectedCrop = crop.key }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                    color = Color.White, textAlign = TextAlign.Center)
                            }
                        }
                        // fill if row has fewer than 3
                        repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }

            // Continue button
            Button(
                onClick = {
                    if (canContinue) {
                        viewModel.setLang(selectedLang)
                        viewModel.saveProfile(name.trim(), selectedCrop)
                        onComplete()
                    }
                },
                enabled = canContinue,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF16A34A),
                    disabledContainerColor = Color.White.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text(t("continueBtn"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = Color.White)
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}
