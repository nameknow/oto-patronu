package com.otopatronu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.otopatronu.screens.OtoPatronuRoot
import com.otopatronu.theme.OtoTheme

class MainActivity : ComponentActivity() {
    private val container: AppContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent {
            OtoTheme {
                OtoPatronuRoot(
                    holder = container.stateHolder,
                    soundPlayer = container.soundPlayer,
                    onExitApp = { finish() }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        container.stateHolder.setAppForeground(true)
    }

    override fun onStop() {
        super.onStop()
        container.stateHolder.setAppForeground(false)
    }

    override fun onDestroy() {
        container.soundPlayer.release()
        super.onDestroy()
    }
}
