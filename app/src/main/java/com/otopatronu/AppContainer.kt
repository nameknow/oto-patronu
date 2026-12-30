package com.otopatronu

import android.content.Context
import com.otopatronu.data.GameDatabase
import com.otopatronu.engine.GameStateHolder

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: GameDatabase = GameDatabase(appContext)
    val stateHolder: GameStateHolder = GameStateHolder(database)
}
