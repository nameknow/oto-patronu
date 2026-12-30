package com.otopatronu.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.otopatronu.data.DailyLedgerEntry
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun ProfitSparkline(
    ledger: List<DailyLedgerEntry>,
    modifier: Modifier = Modifier
) {
    val points = if (ledger.isEmpty()) listOf(350_000L, 350_000L) else ledger.map { it.cashEnd }
    val minVal = points.minOrNull() ?: 0L
    val maxVal = points.maxOrNull() ?: 1L
    val range = (maxVal - minVal).coerceAtLeast(1L)
    val delta = points.last() - points.first()
    val lineColor = when {
        delta > 0L -> OtoColors.Emerald
        delta < 0L -> OtoColors.Crimson
        else -> OtoColors.Gold
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(OtoColors.Surface, RoundedCornerShape(8.dp))
            .border(1.dp, OtoColors.Border, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Kasa Grafiği (${ledger.size} Gün)", style = MaterialTheme.typography.titleSmall)
            Text(
                text = MoneyFormat.tlSigned(delta),
                style = tnumStyle(MaterialTheme.typography.labelLarge.copy(color = lineColor))
            )
        }
        Spacer(Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
        ) {
            val w = size.width
            val h = size.height
            // Horizontal hairline grid
            for (i in 0..2) {
                val y = h * (i / 2f)
                drawLine(OtoColors.Border, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }
            val stepX = if (points.size <= 1) w else w / (points.size - 1).toFloat()
            val path = Path()
            points.forEachIndexed { idx, value ->
                val x = idx * stepX
                val norm = (value - minVal).toFloat() / range.toFloat()
                val y = h - (norm * (h * 0.84f) + h * 0.08f)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
            // Last point marker
            val lastNorm = (points.last() - minVal).toFloat() / range.toFloat()
            val lastY = h - (lastNorm * (h * 0.84f) + h * 0.08f)
            drawCircle(lineColor, radius = 5f, center = Offset(w, lastY))
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Alt: ${MoneyFormat.tlCompact(minVal)}", style = tnumStyle(MaterialTheme.typography.bodySmall))
            Text("Üst: ${MoneyFormat.tlCompact(maxVal)}", style = tnumStyle(MaterialTheme.typography.bodySmall))
        }
    }
}
