package com.otopatronu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.otopatronu.components.TopHudBar
import com.otopatronu.data.V3ProgressStore
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.engine.GameStateHolder
import com.otopatronu.screens.AuctionEntryPane
import com.otopatronu.screens.AuctionScreen
import com.otopatronu.screens.CrisisRescueSheet
import com.otopatronu.screens.GarageScreen
import com.otopatronu.screens.InspectionScreen
import com.otopatronu.screens.MarketScreen
import com.otopatronu.screens.NegotiationSheet
import com.otopatronu.screens.OnboardingScreen
import com.otopatronu.screens.ProgressScreen
import com.otopatronu.screens.SellOfferSheet
import com.otopatronu.screens.ShopScreen
import com.otopatronu.screens.ShowroomScreen
import com.otopatronu.screens.WorkshopScreen
import com.otopatronu.theme.OtoColors
import com.otopatronu.theme.OtoTheme

private enum class AppSection(val label: String, val icon: ImageVector) {
    DUKKAN("Dükkân", Icons.Outlined.Home),
    SARISITE("SarıSite", Icons.Outlined.Newspaper),
    IHALE("İhale", Icons.Outlined.Gavel),
    GARAJ("Garaj", Icons.Outlined.DirectionsCar),
    GELISIM("Gelişim", Icons.Outlined.TrendingUp),
    MAGAZA("Mağaza", Icons.Outlined.ShoppingBag)
}

class MainActivity : ComponentActivity() {
    private val container: AppContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent { OtoTheme { OtoPatronuRoot(container.stateHolder) } }
    }
}

@Composable
private fun OtoPatronuRoot(holder: GameStateHolder) {
    val context = LocalContext.current
    val v3Store = remember(context) { V3ProgressStore(context) }
    var ownedEquipment by remember { mutableStateOf(v3Store.loadOwnedEquipment()) }
    var unlockedSkills by remember { mutableStateOf(v3Store.loadUnlockedSkills()) }
    var favorites by remember { mutableStateOf(v3Store.loadFavorites()) }
    var activeSection by remember { mutableStateOf(AppSection.DUKKAN) }
    var workshopOpen by remember { mutableStateOf(false) }

    val ui by holder.uiState.collectAsStateWithLifecycle()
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
        topBar = { TopHudBar(ui.save, ui.statusBanner, holder::clearBanner, holder::endDay) },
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
                            indicatorColor = OtoColors.GoldDim,
                            unselectedIconColor = OtoColors.TextMuted,
                            unselectedTextColor = OtoColors.TextMuted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                ui.activeAuction != null -> AuctionScreen(
                    ui.activeAuction!!, ui.save.cash, holder::placeAuctionBid,
                    holder::readAuctionBluff, holder::passAuction, holder::closeAuction
                )
                listing != null -> InspectionScreen(
                    car = listing.car,
                    priceLabel = "İlan Fiyatı",
                    priceValue = listing.askingPrice,
                    isListing = true,
                    sellerLabel = "${listing.sellerName} (${listing.archetype.label})",
                    onBack = holder::closeInspection,
                    onRunInspection = { holder.performInspectionOnListing(listing.id) },
                    onStartNegotiation = { holder.startBuyNegotiation(listing.id) },
                    onBuyInstant = { holder.buyListingInstant(listing.id) },
                    ownedEquipment = ownedEquipment
                )
                owned != null -> InspectionScreen(
                    car = owned,
                    priceLabel = "Tahmini Değer",
                    priceValue = EconomyEngine.calculateFairMarketValue(owned, ui.save.season, ui.save.activeEvent, !owned.inspected),
                    isListing = false,
                    sellerLabel = null,
                    onBack = holder::closeInspection,
                    onRunInspection = { holder.performInspectionOnOwned(owned.uid) },
                    ownedEquipment = ownedEquipment
                )
                workshopOpen -> WorkshopScreen(
                    save = ui.save,
                    selectedCarUid = ui.selectedWorkshopCarId,
                    onSelectCar = holder::selectWorkshopCar,
                    onApplyMod = { uid, mod ->
                        val discount = if (ownedEquipment.contains("takim_cantasi")) 0.10 else 0.0
                        holder.applyWorkshopMod(uid, mod, discount)
                    }
                )
                activeSection == AppSection.DUKKAN -> ShowroomScreen(
                    save = ui.save,
                    onEndDay = holder::endDay,
                    onGoMarket = { activeSection = AppSection.SARISITE },
                    onGoGarage = { activeSection = AppSection.GARAJ },
                    onGoProgress = { activeSection = AppSection.GELISIM },
                    onGoShop = { activeSection = AppSection.MAGAZA }
                )
                activeSection == AppSection.SARISITE -> MarketScreen(
                    save = ui.save,
                    selectedChannel = ui.marketChannel,
                    favorites = favorites,
                    onToggleFavorite = { id ->
                        favorites = if (favorites.contains(id)) favorites - id else favorites + id
                        v3Store.saveFavorites(favorites)
                    },
                    onSelectChannel = holder::selectMarketChannel,
                    onScanMarket = holder::endDay,
                    onInspectListing = holder::openListingDetail,
                    onBuyInstant = holder::buyListingInstant,
                    onNegotiateListing = holder::startBuyNegotiation,
                    onStartAuction = holder::startNewAuction,
                    onFulfillVip = holder::fulfillVipOrder,
                    onOpenSellSheet = holder::openSellSheet
                )
                activeSection == AppSection.IHALE -> Box(Modifier.fillMaxSize().padding(14.dp)) {
                    AuctionEntryPane(save = ui.save, onStartAuction = holder::startNewAuction)
                }
                activeSection == AppSection.GARAJ -> GarageScreen(
                    save = ui.save,
                    onGoMarket = { activeSection = AppSection.SARISITE },
                    onInspectOwned = holder::openOwnedInspection,
                    onOpenWorkshop = { id -> holder.selectWorkshopCar(id); workshopOpen = true },
                    onOpenSellSheet = holder::openSellSheet
                )
                activeSection == AppSection.GELISIM -> ProgressScreen(
                    save = ui.save,
                    snapshotDays = ui.snapshotDays,
                    unlockedSkills = unlockedSkills,
                    onUnlockSkill = { id ->
                        unlockedSkills = unlockedSkills + id
                        v3Store.saveUnlockedSkills(unlockedSkills)
                    },
                    onUpgradeTier = holder::upgradeTier,
                    onTakeLoan = holder::takeLoan,
                    onHireAdvisor = holder::hireSalesAdvisor,
                    onOpenBranch = holder::openDistrictBranch,
                    onBuyFleet = holder::buyFleetUnit,
                    onRestoreSnapshot = holder::restoreSnapshot,
                    onResetCareer = {
                        v3Store.clearAll()
                        ownedEquipment = emptySet()
                        unlockedSkills = emptySet()
                        favorites = emptySet()
                        holder.resetCareer()
                    }
                )
                else -> ShopScreen(
                    save = ui.save,
                    ownedEquipment = ownedEquipment,
                    onBuyEquipment = { item ->
                        if (holder.spendCash(item.price, "${item.title} satın alındı!")) {
                            ownedEquipment = ownedEquipment + item.id
                            v3Store.saveOwnedEquipment(ownedEquipment)
                        }
                    }
                )
            }
        }
    }

    ui.activeNegotiation?.let {
        NegotiationSheet(
            session = it,
            onAskQuestion = holder::askNegotiationQuestion,
            onAttemptBluff = holder::attemptNegotiationBluff,
            onPresentFlaw = holder::presentNegotiationFlaw,
            onPresentStrength = holder::presentNegotiationStrength,
            onSubmitOffer = holder::submitNegotiationOffer,
            onAcceptCurrent = holder::acceptCurrentNegotiation,
            onClose = holder::closeNegotiation
        )
    }
    ui.sellingCarId?.let { id ->
        ui.save.inventory.firstOrNull { it.uid == id }?.let { car ->
            SellOfferSheet(
                car, ui.save.buyerOffers.filter { it.carUid == id }, ui.save.season, ui.save.activeEvent,
                holder::closeSellSheet, { p, h -> holder.listCarForSale(id, p, h) },
                { o, h -> holder.startSellNegotiation(id, o, h) }, { o, h -> holder.acceptSellOfferInstant(id, o, h) }
            )
        }
    }
    if (ui.save.crisisActive) CrisisRescueSheet(ui.save, holder::resolveCrisis)
}
