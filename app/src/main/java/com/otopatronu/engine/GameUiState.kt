package com.otopatronu.engine

import com.otopatronu.data.AppSettings
import com.otopatronu.data.DailyRecapSummary
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.HapticSignal
import com.otopatronu.data.LiveNotification
import com.otopatronu.data.SoldCarRecord
import com.otopatronu.data.SoundSignal
import com.otopatronu.data.StoredProgress

data class GameUiState(
    val isLoading: Boolean = true,
    val realm: AppRealm = AppRealm.MainMenu(MainMenuRoute.MAIN_MENU),
    val save: GameSaveState = GameSaveState(),
    val settings: AppSettings = AppSettings(),
    val inspectionSheetListingId: String? = null,
    val callingListingId: String? = null,
    val sellingCarId: String? = null,
    val selectedWorkshopCarId: String? = null,
    val activeNegotiation: NegotiationSession? = null,
    val activeAuction: AuctionState? = null,
    val snapshotDays: List<Int> = emptyList(),
    val salesHistory: List<SoldCarRecord> = emptyList(),
    val liveNotification: LiveNotification? = null,
    val dailyRecap: DailyRecapSummary? = null,
    val statusBanner: String? = null,
    val hapticSignal: HapticSignal? = null,
    val soundSignal: SoundSignal? = null,
    val ownedEquipment: Set<String> = emptySet(),
    val unlockedSkills: Set<String> = emptySet(),
    val favorites: Set<String> = emptySet(),
    val showReturnToMenuDialog: Boolean = false,
    val showExitAppDialog: Boolean = false,
    val crisisSheetDismissed: Boolean = false,
    val isMutationBusy: Boolean = false
) {
    fun currentProgress(): StoredProgress = StoredProgress(
        ownedEquipment = ownedEquipment.toList(),
        unlockedSkills = unlockedSkills.toList(),
        favorites = favorites.toList()
    )
}
