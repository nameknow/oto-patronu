package com.otopatronu.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.data.CareerTier
import com.otopatronu.data.GameSaveState
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun ShowroomStageBanner(
    save: GameSaveState,
    dailyNet: Long,
    onEndDay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when (save.tier) {
        CareerTier.SOKAK_ALSATCISI -> OtoColors.Amber
        CareerTier.MAHALLE_GALERISI -> OtoColors.Cyan
        CareerTier.OTO_CENTER_SHOWROOM -> OtoColors.Gold
        CareerTier.LUKS_ITHALAT_FILOSU -> OtoColors.Purple
        CareerTier.OTOMOTIV_IMPARATORLUGU -> OtoColors.Emerald
    }
    val stageSubtitle = when (save.tier) {
        CareerTier.SOKAK_ALSATCISI -> "Açık Otopark · Başlangıç Noktası"
        CareerTier.MAHALLE_GALERISI -> "Işıklı Tabela · Mahalle Güven Noktası"
        CareerTier.OTO_CENTER_SHOWROOM -> "Cam Cephe · Kurumsal Oto Center"
        CareerTier.LUKS_ITHALAT_FILOSU -> "Mermer Zemin · VIP Koleksiyon Salonu"
        CareerTier.OTOMOTIV_IMPARATORLUGU -> "Genel Merkez · Şehir Çapında İmparatorluk"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(OtoColors.Elevated, OtoColors.Surface, OtoColors.Asphalt)
                )
            )
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
    ) {
        // Architectural showroom spotlight backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.15f),
                    radius = w * 0.55f
                )
            )
            // Subtle architectural floor grid lines
            val floorY = h * 0.78f
            drawLine(accent.copy(alpha = 0.18f), Offset(0f, floorY), Offset(w, floorY), strokeWidth = 1.5f)
            for (i in 1..5) {
                val x = w * (i / 6f)
                drawLine(Color.White.copy(alpha = 0.05f), Offset(x, 0f), Offset(x, floorY), strokeWidth = 1f)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.WorkspacePremium,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "SEVİYE ${save.tier.level} · ${save.tier.title.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = save.galleryName,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1
                    )
                    Text(
                        text = stageSubtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextSecondary)
                    )
                }

                Button(
                    onClick = onEndDay,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OtoColors.Gold,
                        contentColor = OtoColors.Asphalt
                    )
                ) {
                    Icon(Icons.Outlined.Nightlight, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Günü Bitir", style = MaterialTheme.typography.labelLarge.copy(color = OtoColors.Asphalt, fontWeight = FontWeight.Bold))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusTag(
                        text = "Satış: ${save.totalSalesCount}",
                        color = OtoColors.Cyan
                    )
                    StatusTag(
                        text = "Etik: %${save.ethicsScore}",
                        color = if (save.ethicsScore >= 75) OtoColors.Emerald else OtoColors.Amber
                    )
                }
                Text(
                    text = "${MoneyFormat.tlSigned(dailyNet)} / gün",
                    style = tnumStyle(
                        MaterialTheme.typography.labelLarge.copy(
                            color = if (dailyNet >= 0L) OtoColors.Emerald else OtoColors.Crimson,
                            fontWeight = FontWeight.Bold
                        )
                    )
                )
            }
        }
    }
}
