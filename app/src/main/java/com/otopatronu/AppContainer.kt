package com.otopatronu

import android.content.Context
import com.otopatronu.data.GameDatabase
import com.otopatronu.data.SharedPrefsSettingsStorage
import com.otopatronu.data.V3ProgressStore
import com.otopatronu.engine.GameStateHolder
import com.otopatronu.engine.SoundEffectPlayer

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: GameDatabase = GameDatabase(appContext)
    val progressStore: V3ProgressStore = V3ProgressStore(appContext)
    val settingsStorage: SharedPrefsSettingsStorage = SharedPrefsSettingsStorage(appContext)
    val soundPlayer: SoundEffectPlayer = SoundEffectPlayer()
    val stateHolder: GameStateHolder = GameStateHolder(
        storage = database,
        progressStorage = progressStore,
        settingsStorage = settingsStorage
    )
}
