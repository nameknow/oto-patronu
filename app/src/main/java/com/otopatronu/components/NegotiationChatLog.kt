package com.otopatronu.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otopatronu.engine.NegotiationTurn
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.tnumStyle

@Composable
fun NegotiationChatLog(
    history: List<NegotiationTurn>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(OtoColors.Asphalt, RoundedCornerShape(14.dp))
            .border(1.dp, OtoColors.Border, RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        history.takeLast(5).forEach { turn ->
            val isPlayer = turn.speaker == "Sen"
            val isAlert = turn.speaker == "Yalan Yakalandı" || turn.speaker == "Anlaşma"
            val align = when {
                isAlert -> Alignment.CenterHorizontally
                isPlayer -> Alignment.End
                else -> Alignment.Start
            }
            val bubbleBg = when {
                turn.speaker == "Yalan Yakalandı" -> OtoColors.CrimsonDim
                turn.speaker == "Anlaşma" -> OtoColors.EmeraldDim
                isPlayer -> OtoColors.GoldDim
                else -> OtoColors.Elevated
            }
            val bubbleBorder = when {
                turn.speaker == "Yalan Yakalandı" -> OtoColors.Crimson
                turn.speaker == "Anlaşma" -> OtoColors.Emerald
                isPlayer -> OtoColors.Gold.copy(alpha = 0.55f)
                else -> OtoColors.Border
            }
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 270.dp)
                        .background(bubbleBg, RoundedCornerShape(12.dp))
                        .border(1.dp, bubbleBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = turn.speaker,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isPlayer) OtoColors.Gold else if (isAlert) OtoColors.Crimson else OtoColors.Cyan,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = turn.message,
                        style = MaterialTheme.typography.bodySmall.copy(color = OtoColors.TextPrimary)
                    )
                    turn.amount?.let {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = MoneyFormat.tl(it),
                            style = tnumStyle(MaterialTheme.typography.labelMedium.copy(color = OtoColors.Gold, fontWeight = FontWeight.Bold))
                        )
                    }
                }
            }
        }
    }
}
