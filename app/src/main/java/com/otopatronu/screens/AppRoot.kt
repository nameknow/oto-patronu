package com.otopatronu.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.otopatronu.components.LiveNotificationCard
import com.otopatronu.components.TopHudBar
import com.otopatronu.engine.AppRealm
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.engine.GameRoute
import com.otopatronu.engine.GameStateHolder
import com.otopatronu.engine.GameTab
import com.otopatronu.engine.GameUiState
import com.otopatronu.engine.NavigationReducer
import com.otopatronu.engine.SoundEffectPlayer
import com.otopatronu.theme.OtoColors

private fun GameTab.icon(): ImageVector = when (this) {
    GameTab.DUKKAN -> Icons.Outlined.Home
    GameTab.SARISITE -> Icons.Outlined.Newspaper
    GameTab.IHALE -> Icons.Outlined.Gavel
    GameTab.GARAJ -> Icons.Outlined.DirectionsCar
    GameTab.GELISIM -> Icons.AutoMirrored.Outlined.TrendingUp
    GameTab.MAGAZA -> Icons.Outlined.ShoppingBag
}

@Composable
fun OtoPatronuRoot(
    holder: GameStateHolder,
    soundPlayer: SoundEffectPlayer,
    onExitApp: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val ui by holder.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(ui.hapticSignal?.id) {
        val sig = ui.hapticSignal ?: return@LaunchedEffect
        if (ui.settings.hapticEnabled) {
            haptic.performHapticFeedback(
                if (sig.strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
            )
        }
    }

    LaunchedEffect(ui.soundSignal?.id) {
        val sig = ui.soundSignal ?: return@LaunchedEffect
        if (ui.settings.soundEnabled) {
            soundPlayer.play(sig.event)
        }
    }

    BackHandler(enabled = !ui.isLoading) {
        if (holder.handleBackPress()) {
            onExitApp()
        }
    }

    if (ui.isLoading) {
        Box(Modifier.fillMaxSize().background(OtoColors.Asphalt), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = OtoColors.Gold)
        }
        return
    }

    when (val realm = ui.realm) {
        is AppRealm.MainMenu -> MainMenuRealmHost(
            route = realm.route,
            ui = ui,
            holder = holder,
            soundPlayer = soundPlayer,
            onExitApp = onExitApp
        )
        is AppRealm.InGame -> InGameRealmHost(
            realm = realm,
            ui = ui,
            holder = holder
        )
    }
}

@Composable
private fun InGameRealmHost(
    realm: AppRealm.InGame,
    ui: GameUiState,
    holder: GameStateHolder
) {
    val topRoute = NavigationReducer.currentGameRoute(realm)

    Scaffold(
        modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt).systemBarsPadding(),
        containerColor = OtoColors.Asphalt,
        topBar = {
            Column {
                TopHudBar(
                    save = ui.save,
                    statusBanner = ui.statusBanner,
                    onDismissBanner = holder::clearBanner,
                    onEndDay = holder::endDay,
                    onOpenMenu = holder::requestReturnToMenu
                )
                if (ui.save.crisisActive && ui.crisisSheetDismissed) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(OtoColors.CrimsonDim)
                            .border(1.dp, OtoColors.Crimson, RoundedCornerShape(10.dp))
                            .clickable { holder.reopenCrisisSheet() }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = OtoColors.Crimson, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Nakit krizi aktif! Kurtarma seçeneklerini açmak için dokun.",
                            style = MaterialTheme.typography.labelMedium.copy(color = OtoColors.TextPrimary, fontWeight = FontWeight.Bold)
                        )
                    }
                }
                if (ui.settings.tipsEnabled) {
                    LiveNotificationCard(
                        notification = ui.liveNotification,
                        onActionClick = holder::openLiveNotificationTarget,
                        onDismiss = holder::dismissLiveNotification
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = OtoColors.Surface, tonalElevation = 0.dp) {
                GameTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = realm.activeTab == tab && topRoute == null,
                        onClick = { holder.selectTab(tab) },
                        icon = { Icon(tab.icon(), contentDescription = tab.label, modifier = Modifier.size(21.dp)) },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 9.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OtoColors.Gold,
                            selectedTextColor = OtoColors.Gold,
                            unselectedIconColor = OtoColors.TextMuted,
                            unselectedTextColor = OtoColors.TextMuted,
                            indicatorColor = OtoColors.GoldDim
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (topRoute) {
                is GameRoute.Auction -> {
                    val auction = ui.activeAuction
                    if (auction != null) {
                        AuctionScreen(
                            auction = auction,
                            cash = ui.save.cash,
                            season = ui.save.season,
                            activeEvent = ui.save.activeEvent,
                            hasTowTruck = "cekici" in ui.ownedEquipment,
                            onBid = holder::placeAuctionBid,
                            onReadBluff = holder::readAuctionBluff,
                            onPass = holder::passAuction,
                            onClose = holder::closeAuction
                        )
                    }
                }

                is GameRoute.ListingDetail -> {
                    val listing = ui.save.listings.firstOrNull { it.id == topRoute.listingId }
                    if (listing != null) {
                        ListingDetailScreen(
                            save = ui.save,
                            listing = listing,
                            hasTowTruck = "cekici" in ui.ownedEquipment,
                            onBack = holder::popGameRoute,
                            onOpenCall = { holder.openSellerCall(listing.id) },
                            onScheduleMeeting = { holder.scheduleMeeting(listing.id) },
                            onOpenInspect = { holder.openStepwiseInspection(listing.id) },
                            onNegotiate = { holder.startBuyNegotiation(listing.id) },
                            onBuyInstant = { holder.buyListingInstant(listing.id) }
                        )
                    } else {
                        LaunchedEffect(topRoute) { holder.popGameRoute() }
                    }
                }

                is GameRoute.OwnedInspection -> {
                    val owned = ui.save.inventory.firstOrNull { it.uid == topRoute.carUid }
                    if (owned != null) {
                        InspectionScreen(
                            car = owned,
                            priceLabel = "Tahmini Değer",
                            priceValue = EconomyEngine.calculateFairMarketValue(owned, ui.save.season, ui.save.activeEvent, !owned.inspected),
                            isListing = false,
                            sellerLabel = null,
                            onBack = holder::popGameRoute,
                            onRunInspection = { holder.performInspectionOnOwned(owned.uid) },
                            onStartNegotiation = null,
                            onBuyInstant = null,
                            ownedEquipment = ui.ownedEquipment
                        )
                    } else {
                        LaunchedEffect(topRoute) { holder.popGameRoute() }
                    }
                }

                is GameRoute.Workshop -> WorkshopScreen(
                    save = ui.save,
                    selectedCarUid = ui.selectedWorkshopCarId ?: topRoute.carUid,
                    onSelectCar = holder::selectWorkshopCar,
                    onApplyMod = holder::applyWorkshopMod,
                    onBack = holder::popGameRoute
                )

                null -> InGameTabContent(tab = realm.activeTab, ui = ui, holder = holder)
            }
        }
    }

    AppOverlays(ui = ui, holder = holder)
}
