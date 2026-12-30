package com.otopatronu.engine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class LiveMarketTicker(
    private val scope: CoroutineScope,
    private val intervalMs: Long = 17_000L,
    private val onTick: () -> Unit
) {
    private var job: Job? = null

    fun setForeground(foreground: Boolean) {
        if (foreground) {
            if (job?.isActive == true) return
            job = scope.launch {
                while (isActive) {
                    delay(intervalMs)
                    onTick()
                }
            }
        } else {
            job?.cancel()
            job = null
        }
    }
}
