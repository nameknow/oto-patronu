package com.otopatronu.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.otopatronu.components.LiveNotificationCard
import com.otopatronu.components.TopHudBar
import com.otopatronu.data.V3ProgressStore
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.engine.GameStateHolder
import com.otopatronu.theme.OtoColors

private enum class AppSection(val label: String, val icon: ImageVector) {
    DUKKAN("Dükkân", Icons.Outlined.Home),
    SARISITE("SarıSite", Icons.Outlined.Newspaper),
    IHALE("İhale", Icons.Outlined.Gavel),
    GARAJ("Garaj", Icons.Outlined.DirectionsCar),
    GELISIM("Gelişim", Icons.Outlined.TrendingUp),
    MAGAZA("Mağaza", Icons.Outlined.ShoppingBag)
}

@Composable
fun OtoPatronuRoot(holder: GameStateHolder) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val v3Store = remember(context) { V3ProgressStore(context) }
    var ownedEquipment by remember { mutableStateOf(v3Store.loadOwnedEquipment()) }
    var unlockedSkills by remember { mutableStateOf(v3Store.loadUnlockedSkills()) }
    var favorites by remember { mutableStateOf(v3Store.loadFavorites()) }
    var activeSection by remember { mutableStateOf(AppSection.DUKKAN) }
    var workshopOpen by remember { mutableStateOf(false) }

    val ui by holder.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(ownedEquipment, unlockedSkills) {
        holder.syncProgression(ownedEquipment, unlockedSkills)
    }

    LaunchedEffect(ui.hapticSignal?.id) {
        val sig = ui.hapticSignal ?: return@LaunchedEffect
        haptic.performHapticFeedback(
            if (sig.strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
        )
    }

    if (ui.isLoading) {
        Box(Modifier.fillMaxSize().background(OtoColors.Asphalt), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = OtoColors.Gold)
        }
        return
    }
    if (!ui.save.initialized) {
        OnboardingScreen(onStart = holder::startNewCareer)
        return
    }

    val listing = ui.inspectingListingId?.let { id -> ui.save.listings.firstOrNull { it.id == id } }
    val owned = ui.inspectingCarId?.let { id -> ui.save.inventory.firstOrNull { it.uid == id } }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt).systemBarsPadding(),
        containerColor = OtoColors.Asphalt,
        topBar = {
            Column {
                TopHudBar(ui.save, ui.statusBanner, holder::clearBanner, holder::endDay)
                LiveNotificationCard(
                    notification = ui.liveNotification,
                    onActionClick = { notif ->
                        holder.dismissLiveNotification()
                        when {
                            notif.targetCarUid != null -> {
                                activeSection = AppSection.GARAJ
                                workshopOpen = false
                                holder.openSellSheet(notif.targetCarUid)
                            }
                            notif.targetListingId != null -> {
                                activeSection = AppSection.SARISITE
                                workshopOpen = false
                                holder.openListingDetail(notif.targetListingId)
                            }
                            else -> {
                                activeSection = AppSection.SARISITE
                                workshopOpen = false
                            }
                        }
                    },
                    onDismiss = holder::dismissLiveNotification
                )
            }
        },
        bottomBar = {
            NavigationBar(containerColor = OtoColors.Surface, tonalElevation = 0.dp) {
                AppSection.entries.forEach { section ->
                    NavigationBarItem(
                        selected = activeSection == section && !workshopOpen,
                        onClick = {
                            holder.closeInspection()
                            holder.closeAuction()
                            workshopOpen = false
                            activeSection = section
                        },
                        icon = { Icon(section.icon, contentDescription = section.label) },
                        label = { Text(section.label, fontSize = 10.sp, maxLines = 1) },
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
            when {
                ui.activeAuction != null -> AuctionScreen(
                    auction = ui.activeAuction!!,
                    cash = ui.save.cash,
                    onBid = holder::placeAuctionBid,
                    onReadBluff = holder::readAuctionBluff,
                    onPass = holder::passAuction,
                    onClose = holder::closeAuction
                )

                listing != null -> ListingDetailScreen(
                    save = ui.save,
                    listing = listing,
                    onBack = holder::closeInspection,
                    onOpenCall = { holder.openSellerCall(listing.id) },
                    onScheduleMeeting = { holder.scheduleMeeting(listing.id) },
                    onOpenInspect = { holder.openStepwiseInspection(listing.id) },
                    onNegotiate = { holder.startBuyNegotiation(listing.id) },
                    onBuyInstant = { holder.buyListingInstant(listing.id) }
                )

                owned != null -> InspectionScreen(
                    car = owned,
                    priceLabel = "Tahmini Değer",
                    priceValue = EconomyEngine.calculateFairMarketValue(owned, ui.save.season, ui.save.activeEvent, !owned.inspected),
                    isListing = false,
                    sellerLabel = null,
                    onBack = holder::closeInspection,
                    onRunInspection = { holder.performInspectionOnOwned(owned.uid) },
                    onStartNegotiation = null,
                    onBuyInstant = null,
                    ownedEquipment = ownedEquipment
                )

                workshopOpen -> WorkshopScreen(
                    save = ui.save,
                    selectedCarUid = ui.selectedWorkshopCarId,
                    onSelectCar = holder::selectWorkshopCar,
                    onApplyMod = { uid, mod ->
                        holder.applyWorkshopMod(uid, mod, extraDiscount = if (ownedEquipment.contains("takim_cantasi")) 0.10 else 0.0)
                    }
                )

                else -> when (activeSection) {
                    AppSection.DUKKAN -> ShowroomScreen(
                        save = ui.save,
                        onEndDay = holder::endDay,
                        onGoMarket = { activeSection = AppSection.SARISITE },
                        onGoGarage = { activeSection = AppSection.GARAJ },
                        onGoProgress = { activeSection = AppSection.GELISIM },
                        onGoShop = { activeSection = AppSection.MAGAZA }
                    )

                    AppSection.SARISITE -> MarketScreen(
                        save = ui.save,
                        favorites = favorites,
                        onToggleFavorite = { id ->
                            favorites = if (favorites.contains(id)) favorites - id else favorites + id
                            v3Store.saveFavorites(favorites)
                        },
                        onScanMarket = holder::endDay,
                        onInspectListing = holder::openListingDetail,
                        onCallSeller = holder::openSellerCall,
                        onNegotiateListing = holder::startBuyNegotiation,
                        onCancelMeeting = holder::cancelMeeting,
                        onFulfillVip = holder::fulfillVipOrder,
                        onOpenSellSheet = holder::openSellSheet
                    )

                    AppSection.IHALE -> AuctionEntryPane(save = ui.save, onStartAuction = holder::startNewAuction)

                    AppSection.GARAJ -> GarageScreen(
                        save = ui.save,
                        onGoMarket = { activeSection = AppSection.SARISITE },
                        onInspectOwned = holder::openOwnedInspection,
                        onOpenWorkshop = { uid -> holder.selectWorkshopCar(uid); workshopOpen = true },
                        onOpenSellSheet = holder::openSellSheet,
                        onExpressComplete = holder::expressCompleteLogistics
                    )

                    AppSection.GELISIM -> ProgressScreen(
                        save = ui.save,
                        snapshotDays = ui.snapshotDays,
                        salesHistory = ui.salesHistory,
                        unlockedSkills = unlockedSkills,
                        onUnlockSkill = { id -> unlockedSkills = unlockedSkills + id; v3Store.saveUnlockedSkills(unlockedSkills) },
                        onUpgradeTier = holder::upgradeTier,
                        onTakeLoan = holder::takeLoan,
                        onHireAdvisor = holder::hireSalesAdvisor,
                        onOpenBranch = holder::openDistrictBranch,
                        onBuyFleet = holder::buyFleetUnit,
                        onRestoreSnapshot = holder::restoreSnapshot,
                        onExportBackup = { holder.exportBackupJson(favorites) },
                        onImportBackup = { raw ->
                            holder.importBackupJson(raw) { eq, sk, fav ->
                                ownedEquipment = eq; unlockedSkills = sk; favorites = fav
                                v3Store.saveOwnedEquipment(eq); v3Store.saveUnlockedSkills(sk); v3Store.saveFavorites(fav)
                            }
                        },
                        onResetCareer = {
                            v3Store.clearAll()
                            ownedEquipment = emptySet(); unlockedSkills = emptySet(); favorites = emptySet()
                            holder.resetCareer()
                        }
                    )

                    AppSection.MAGAZA -> ShopScreen(
                        save = ui.save,
                        ownedEquipment = ownedEquipment,
                        onBuyEquipment = { item ->
                            if (holder.spendCash(item.price, "${item.title} satın alındı.")) {
                                ownedEquipment = ownedEquipment + item.id
                                v3Store.saveOwnedEquipment(ownedEquipment)
                            }
                        }
                    )
                }
            }
        }
    }

    AppOverlays(ui = ui, holder = holder, ownedEquipment = ownedEquipment, unlockedSkills = unlockedSkills)
}
