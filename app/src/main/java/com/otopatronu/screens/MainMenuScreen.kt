package com.otopatronu.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AddBusiness
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otopatronu.components.ContinueCareerCard
import com.otopatronu.components.MenuActionRow
import com.otopatronu.components.OtoPatronuEmblem
import com.otopatronu.components.StatusTag
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.rememberAsyncEmbeddedAsset
import com.otopatronu.theme.OtoColors

@Composable
fun MainMenuScreen(
    save: GameSaveState,
    statusBanner: String?,
    showExitDialog: Boolean,
    onContinue: () -> Unit,
    onCreateCareer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onOpenAbout: () -> Unit,
    onDismissBanner: () -> Unit,
    onDismissExitDialog: () -> Unit,
    onConfirmExit: () -> Unit
) {
    val backdrop = rememberAsyncEmbeddedAsset("stage_4", "stage_1")
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing))
    }

    Box(modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt)) {
        if (backdrop != null) {
            Image(
                bitmap = backdrop,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to OtoColors.Asphalt.copy(alpha = 0.58f),
                        0.32f to OtoColors.Asphalt.copy(alpha = 0.72f),
                        0.68f to OtoColors.Asphalt.copy(alpha = 0.94f),
                        1.0f to OtoColors.Asphalt
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.TopCenter)
                .background(OtoColors.Gold)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp)
                .graphicsLayer {
                    alpha = entrance.value
                    translationY = (1f - entrance.value) * 24f
                },
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OtoPatronuEmblem()
                    Column(modifier = Modifier.weight(1f)) {
                        StatusTag("ÇEVRİMDIŞI SİMÜLASYON", OtoColors.Gold, OtoColors.GoldDim)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "OTO PATRONU",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 28.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp,
                                color = OtoColors.TextPrimary
                            )
                        )
                        Text(
                            text = "İkinci El Otomobil Ticaret Simülasyonu",
                            style = MaterialTheme.typography.bodyMedium.copy(color = OtoColors.TextSecondary)
                        )
                    }
                }

                if (!statusBanner.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(OtoColors.Surface.copy(alpha = 0.92f))
                            .border(1.dp, OtoColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .clickable { onDismissBanner() }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(statusBanner, style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ContinueCareerCard(save = save, onContinue = onContinue)

                if (save.initialized) {
                    OutlinedButton(
                        onClick = onCreateCareer,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = SolidColor(OtoColors.Gold.copy(alpha = 0.7f))),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = OtoColors.Surface.copy(alpha = 0.85f),
                            contentColor = OtoColors.TextPrimary
                        )
                    ) {
                        Icon(Icons.Outlined.AddBusiness, contentDescription = null, tint = OtoColors.Gold, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Kariyer Oluştur", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                } else {
                    Button(
                        onClick = onCreateCareer,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                    ) {
                        Icon(Icons.Outlined.AddBusiness, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Kariyer Oluştur",
                            style = MaterialTheme.typography.titleMedium.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(OtoColors.Surface.copy(alpha = 0.92f))
                        .border(1.dp, OtoColors.Border, RoundedCornerShape(16.dp))
                ) {
                    MenuActionRow(Icons.Outlined.Tune, "Ayarlar", "Ses, titreşim ve ipucu kartları", onOpenSettings)
                    Box(Modifier.fillMaxWidth().height(1.dp).background(OtoColors.Border))
                    MenuActionRow(Icons.AutoMirrored.Outlined.MenuBook, "Nasıl Oynanır", "Alım, ekspertiz, pazarlık ve satış rehberi", onOpenHowToPlay)
                    Box(Modifier.fillMaxWidth().height(1.dp).background(OtoColors.Border))
                    MenuActionRow(Icons.Outlined.Info, "Hakkında", "Sürüm 1.0.0 · Çevrimdışı yerel simülasyon", onOpenAbout)
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = onDismissExitDialog,
            containerColor = OtoColors.Surface,
            titleContentColor = OtoColors.TextPrimary,
            textContentColor = OtoColors.TextSecondary,
            title = { Text("Uygulamadan Çıkılsın mı?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Kayıtlı kariyerin yerel veritabanında güvende tutulur.") },
            confirmButton = {
                Button(
                    onClick = onConfirmExit,
                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                ) { Text("Çıkış Yap", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = onDismissExitDialog) { Text("İptal", color = OtoColors.TextSecondary) }
            }
        )
    }
}
