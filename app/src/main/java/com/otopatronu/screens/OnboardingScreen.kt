package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

private val gallerySuggestions = listOf("Anadolu Oto Galeri", "Ege Motorlu Araçlar", "Bosphorus Auto", "Marmara Galeri")
private val ownerSuggestions = listOf("Kaan", "Mert", "Selin", "Emre")

@Composable
fun OnboardingScreen(
    hasExistingCareer: Boolean = false,
    existingGalleryName: String = "",
    existingDay: Int = 1,
    onBack: (() -> Unit)? = null,
    onStart: (playerName: String, galleryName: String) -> Unit
) {
    var galleryName by remember { mutableStateOf("Anadolu Oto Galeri") }
    var playerName by remember { mutableStateOf("Kaan") }
    var showValidationError by remember { mutableStateOf(false) }
    var showOverwriteConfirm by remember { mutableStateOf(false) }

    val cleanGallery = galleryName.trim()
    val cleanPlayer = playerName.trim()
    val isValid = cleanGallery.length >= 2 && cleanPlayer.length >= 2

    val submitAction = {
        if (!isValid) {
            showValidationError = true
        } else if (hasExistingCareer) {
            showOverwriteConfirm = true
        } else {
            onStart(cleanPlayer, cleanGallery)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OtoColors.Asphalt)
            .systemBarsPadding()
    ) {
        if (onBack != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri", tint = OtoColors.TextPrimary)
                }
                Column {
                    Text("Kariyer Oluştur", style = MaterialTheme.typography.titleLarge)
                    Text("Yeni galeri kimliğini ve işletmecini belirle", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(OtoColors.Surface)
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Text("BAŞLANGIÇ ŞARTLARI", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(10.dp))
                    TermRow("Başlangıç Sermayesi", MoneyFormat.tl(350_000L))
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = OtoColors.Border)
                    TermRow("Kademe", "1 · Sokak Al-Satçısı")
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = OtoColors.Border)
                    TermRow("Garaj Kapasitesi", "2 Araç")
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = OtoColors.Border)
                    TermRow("Günlük Sabit Kira", MoneyFormat.tl(1_200L))
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = OtoColors.Border)
                    TermRow("Çalışma Modu", "%100 Çevrimdışı · Reklamsız")
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = galleryName,
                        onValueChange = { if (it.length <= 32) { galleryName = it; showValidationError = false } },
                        label = { Text("Galeri Adı") },
                        placeholder = { Text("Örn: Anadolu Oto Galeri") },
                        isError = showValidationError && cleanGallery.length < 2,
                        supportingText = if (showValidationError && cleanGallery.length < 2) {
                            { Text("En az 2 karakterlik bir galeri adı girin.", color = OtoColors.Crimson) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = careerFieldColors()
                    )
                    SuggestionChipRow(gallerySuggestions, galleryName) { galleryName = it; showValidationError = false }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = playerName,
                        onValueChange = { if (it.length <= 24) { playerName = it; showValidationError = false } },
                        label = { Text("İşletme Sahibi Adı") },
                        placeholder = { Text("Örn: Kaan") },
                        isError = showValidationError && cleanPlayer.length < 2,
                        supportingText = if (showValidationError && cleanPlayer.length < 2) {
                            { Text("En az 2 karakterlik işletme sahibi adı girin.", color = OtoColors.Crimson) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = careerFieldColors()
                    )
                    SuggestionChipRow(ownerSuggestions, playerName) { playerName = it; showValidationError = false }
                }
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = submitAction,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
            ) {
                Text(
                    text = "Kariyere Başla",
                    style = MaterialTheme.typography.titleMedium.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.ExtraBold)
                )
            }
        }
    }

    if (showOverwriteConfirm) {
        AlertDialog(
            onDismissRequest = { showOverwriteConfirm = false },
            containerColor = OtoColors.Surface,
            titleContentColor = OtoColors.TextPrimary,
            textContentColor = OtoColors.TextSecondary,
            title = { Text("Mevcut Kariyer Silinsin mi?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Kayıtlı '${existingGalleryName.ifBlank { "Mevcut Galeri" }}' (Gün $existingDay) kariyerinin üzerine yazılacak ve sıfırdan yeni kariyer başlatılacak. Devam etmek istiyor musun?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showOverwriteConfirm = false
                        onStart(cleanPlayer, cleanGallery)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Crimson, contentColor = OtoColors.TextPrimary)
                ) { Text("Üzerine Yaz ve Başla", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showOverwriteConfirm = false }) {
                    Text("Vazgeç", color = OtoColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SuggestionChipRow(items: List<String>, selected: String, onPick: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { label ->
            val active = selected.trim().equals(label, ignoreCase = true)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (active) OtoColors.GoldDim else OtoColors.Surface)
                    .border(1.dp, if (active) OtoColors.Gold else OtoColors.Border, RoundedCornerShape(18.dp))
                    .clickable { onPick(label) }
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (active) OtoColors.Gold else OtoColors.TextSecondary,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                )
            }
        }
    }
}

@Composable
private fun careerFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = OtoColors.Gold,
    unfocusedBorderColor = OtoColors.Border,
    errorBorderColor = OtoColors.Crimson,
    focusedTextColor = OtoColors.TextPrimary,
    unfocusedTextColor = OtoColors.TextPrimary,
    focusedLabelColor = OtoColors.Gold,
    unfocusedLabelColor = OtoColors.TextSecondary,
    cursorColor = OtoColors.Gold
)

@Composable
private fun TermRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary))
        Text(value, style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = OtoColors.TextPrimary)))
    }
}
