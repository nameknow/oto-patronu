package com.otopatronu.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.otopatronu.data.SoundEvent
import com.otopatronu.engine.GameStateHolder
import com.otopatronu.engine.GameTab
import com.otopatronu.engine.GameUiState
import com.otopatronu.engine.MainMenuRoute
import com.otopatronu.engine.SoundEffectPlayer

@Composable
internal fun MainMenuRealmHost(
    route: MainMenuRoute,
    ui: GameUiState,
    holder: GameStateHolder,
    soundPlayer: SoundEffectPlayer,
    onExitApp: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    when (route) {
        MainMenuRoute.MAIN_MENU -> MainMenuScreen(
            save = ui.save,
            statusBanner = ui.statusBanner,
            showExitDialog = ui.showExitAppDialog,
            onContinue = holder::continueCareer,
            onCreateCareer = { holder.openMainMenuRoute(MainMenuRoute.CREATE_CAREER) },
            onOpenSettings = { holder.openMainMenuRoute(MainMenuRoute.SETTINGS) },
            onOpenHowToPlay = { holder.openMainMenuRoute(MainMenuRoute.HOW_TO_PLAY) },
            onOpenAbout = { holder.openMainMenuRoute(MainMenuRoute.ABOUT) },
            onDismissBanner = holder::clearBanner,
            onDismissExitDialog = holder::dismissExitAppDialog,
            onConfirmExit = {
                holder.dismissExitAppDialog()
                onExitApp()
            }
        )
        MainMenuRoute.CREATE_CAREER -> OnboardingScreen(
            hasExistingCareer = ui.save.initialized,
            existingGalleryName = ui.save.galleryName,
            existingDay = ui.save.day,
            onBack = { holder.openMainMenuRoute(MainMenuRoute.MAIN_MENU) },
            onStart = holder::startNewCareer
        )
        MainMenuRoute.SETTINGS -> SettingsScreen(
            settings = ui.settings,
            onToggleSound = { enabled ->
                holder.setSoundEnabled(enabled)
                if (enabled) soundPlayer.play(SoundEvent.CLICK)
            },
            onToggleHaptic = { enabled ->
                holder.setHapticEnabled(enabled)
                if (enabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onToggleTips = holder::setTipsEnabled,
            onBack = { holder.openMainMenuRoute(MainMenuRoute.MAIN_MENU) }
        )
        MainMenuRoute.HOW_TO_PLAY -> HowToPlayScreen(
            onBack = { holder.openMainMenuRoute(MainMenuRoute.MAIN_MENU) }
        )
        MainMenuRoute.ABOUT -> AboutScreen(
            onBack = { holder.openMainMenuRoute(MainMenuRoute.MAIN_MENU) }
        )
    }
}

@Composable
internal fun InGameTabContent(
    tab: GameTab,
    ui: GameUiState,
    holder: GameStateHolder
) {
    when (tab) {
        GameTab.DUKKAN -> ShowroomScreen(
            save = ui.save,
            showTips = ui.settings.tipsEnabled,
            onEndDay = holder::endDay,
            onGoMarket = { holder.selectTab(GameTab.SARISITE) },
            onGoGarage = { holder.selectTab(GameTab.GARAJ) },
            onGoProgress = { holder.selectTab(GameTab.GELISIM) },
            onGoShop = { holder.selectTab(GameTab.MAGAZA) }
        )

        GameTab.SARISITE -> MarketScreen(
            save = ui.save,
            favorites = ui.favorites,
            onToggleFavorite = holder::toggleFavorite,
            onScanMarket = holder::endDay,
            onInspectListing = holder::openListingDetail,
            onCallSeller = holder::openSellerCall,
            onNegotiateListing = holder::startBuyNegotiation,
            onCancelMeeting = holder::cancelMeeting,
            onFulfillVip = holder::fulfillVipOrder,
            onOpenSellSheet = holder::openSellSheet
        )

        GameTab.IHALE -> AuctionEntryPane(save = ui.save, onStartAuction = holder::startNewAuction)

        GameTab.GARAJ -> GarageScreen(
            save = ui.save,
            onGoMarket = { holder.selectTab(GameTab.SARISITE) },
            onInspectOwned = holder::openOwnedInspection,
            onOpenWorkshop = holder::openWorkshop,
            onOpenSellSheet = holder::openSellSheet,
            onExpressComplete = holder::expressCompleteLogistics
        )

        GameTab.GELISIM -> ProgressScreen(
            save = ui.save,
            snapshotDays = ui.snapshotDays,
            salesHistory = ui.salesHistory,
            unlockedSkills = ui.unlockedSkills,
            onUnlockSkill = holder::unlockSkill,
            onUpgradeTier = holder::upgradeTier,
            onTakeLoan = holder::takeLoan,
            onHireAdvisor = holder::hireSalesAdvisor,
            onOpenBranch = holder::openDistrictBranch,
            onBuyFleet = holder::buyFleetUnit,
            onRestoreSnapshot = holder::restoreSnapshot,
            onExportBackup = holder::exportBackupJson,
            onImportBackup = { raw -> holder.importBackupJson(raw) },
            onResetCareer = holder::resetCareer
        )

        GameTab.MAGAZA -> ShopScreen(
            save = ui.save,
            ownedEquipment = ui.ownedEquipment,
            onBuyEquipment = holder::buyEquipment
        )
    }
}
