package com.otopatronu.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay

@Composable
fun rememberNowMs(tickEveryMs: Long = 1_000L): State<Long> =
    produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(tickEveryMs)
            value = System.currentTimeMillis()
        }
    }

fun formatCountdown(remainingSeconds: Int): String {
    val sec = remainingSeconds.coerceAtLeast(0)
    val mins = sec / 60
    val rem = sec % 60
    return if (mins > 0) "${mins}dk ${rem.toString().padStart(2, '0')}sn" else "${rem}sn"
}
