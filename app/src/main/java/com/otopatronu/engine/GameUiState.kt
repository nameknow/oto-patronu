package com.otopatronu.engine

import com.otopatronu.data.DailyRecapSummary
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.HapticSignal
import com.otopatronu.data.LiveNotification
import com.otopatronu.data.MarketChannelTab
import com.otopatronu.data.NavTab
import com.otopatronu.data.SoldCarRecord

data class GameUiState(
    val isLoading: Boolean = true,
    val save: GameSaveState = GameSaveState(),
    val activeTab: NavTab = NavTab.GALERI,
    val marketChannel: MarketChannelTab = MarketChannelTab.OTO_PAZARI,
    val inspectingCarId: String? = null,
    val inspectingListingId: String? = null,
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
    val ownedEquipment: Set<String> = emptySet(),
    val unlockedSkills: Set<String> = emptySet()
)
