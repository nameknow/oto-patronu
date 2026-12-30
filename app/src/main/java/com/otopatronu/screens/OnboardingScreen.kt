package com.otopatronu.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.components.MoneyFormat
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun OnboardingScreen(onStart: (playerName: String, galleryName: String) -> Unit) {
    var playerName by remember { mutableStateOf("Kaan") }
    var galleryName by remember { mutableStateOf("Anadolu Oto Galeri") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OtoColors.Asphalt)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(OtoColors.Surface, RoundedCornerShape(10.dp))
                        .border(1.dp, OtoColors.Gold.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(44.dp)) {
                        val w = size.width
                        val h = size.height
                        drawArc(
                            color = OtoColors.Border,
                            startAngle = 150f,
                            sweepAngle = 240f,
                            useCenter = false,
                            topLeft = Offset(2f, 2f),
                            size = Size(w - 4f, h - 4f),
                            style = Stroke(width = 3f)
                        )
                        drawArc(
                            color = OtoColors.Gold,
                            startAngle = 160f,
                            sweepAngle = 130f,
                            useCenter = false,
                            topLeft = Offset(2f, 2f),
                            size = Size(w - 4f, h - 4f),
                            style = Stroke(width = 3.5f)
                        )
                        val car = Path().apply {
                            moveTo(w * 0.14f, h * 0.60f)
                            lineTo(w * 0.28f, h * 0.42f)
                            lineTo(w * 0.66f, h * 0.42f)
                            lineTo(w * 0.84f, h * 0.56f)
                            lineTo(w * 0.86f, h * 0.68f)
                            lineTo(w * 0.14f, h * 0.68f)
                            close()
                        }
                        drawPath(car, color = OtoColors.Gold)
                        drawCircle(OtoColors.Asphalt, radius = w * 0.08f, center = Offset(w * 0.30f, h * 0.68f))
                        drawCircle(OtoColors.Asphalt, radius = w * 0.08f, center = Offset(w * 0.70f, h * 0.68f))
                    }
                }
                Column {
                    Text(
                        text = "OTO PATRONU",
                        style = MaterialTheme.typography.headlineMedium.copy(color = OtoColors.TextPrimary)
                    )
                    Text(
                        text = "Çevrimdışı Galeri Kariyer Simülasyonu",
                        style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary)
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OtoColors.Surface, RoundedCornerShape(8.dp))
                    .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
                    .padding(14.dp)
            ) {
                Text("BAŞLANGIÇ ŞARTLARI", style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold))
                Spacer(Modifier.height(10.dp))
                TermRow("Kasa Sermayesi", MoneyFormat.tl(350_000L))
                HorizontalDivider(Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = OtoColors.Border)
                TermRow("Kademe", "1 · Sokak Al-Satçısı")
                HorizontalDivider(Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = OtoColors.Border)
                TermRow("Park Kapasitesi", "2 Araç")
                HorizontalDivider(Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = OtoColors.Border)
                TermRow("Günlük Sabit Kira", MoneyFormat.tl(1_200L))
                HorizontalDivider(Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = OtoColors.Border)
                TermRow("Çalışma Modu", "%100 Çevrimdışı · Reklamsız")
            }

            Spacer(Modifier.height(22.dp))

            OutlinedTextField(
                value = playerName,
                onValueChange = { if (it.length <= 24) playerName = it },
                label = { Text("İşletmeci Adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OtoColors.Gold,
                    unfocusedBorderColor = OtoColors.Border,
                    focusedTextColor = OtoColors.TextPrimary,
                    unfocusedTextColor = OtoColors.TextPrimary,
                    focusedLabelColor = OtoColors.Gold,
                    unfocusedLabelColor = OtoColors.TextSecondary,
                    cursorColor = OtoColors.Gold
                )
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = galleryName,
                onValueChange = { if (it.length <= 32) galleryName = it },
                label = { Text("Galeri Tabelası") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OtoColors.Gold,
                    unfocusedBorderColor = OtoColors.Border,
                    focusedTextColor = OtoColors.TextPrimary,
                    unfocusedTextColor = OtoColors.TextPrimary,
                    focusedLabelColor = OtoColors.Gold,
                    unfocusedLabelColor = OtoColors.TextSecondary,
                    cursorColor = OtoColors.Gold
                )
            )
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onStart(playerName, galleryName) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
        ) {
            Text(
                text = "Kariyere Başla",
                style = MaterialTheme.typography.titleMedium.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun TermRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary))
        Text(value, style = tnumStyle(MaterialTheme.typography.titleSmall.copy(color = OtoColors.TextPrimary)))
    }
}
