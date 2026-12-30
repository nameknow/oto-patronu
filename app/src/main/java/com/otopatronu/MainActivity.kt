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
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.otopatronu.components.TopHudBar
import com.otopatronu.data.NavTab
import com.otopatronu.engine.EconomyEngine
import com.otopatronu.engine.GameStateHolder
import com.otopatronu.screens.*
import com.otopatronu.theme.OtoColors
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
        setContent { OtoTheme { OtoPatronuRoot(container.stateHolder) } }
    }
}

@Composable
private fun OtoPatronuRoot(holder: GameStateHolder) {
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
    val tabs = listOf(
        NavTab.GALERI to Icons.Outlined.DirectionsCar,
        NavTab.PAZAR to Icons.Outlined.Storefront,
        NavTab.SANAYI to Icons.Outlined.Build,
        NavTab.KARIYER to Icons.Outlined.Leaderboard
    )

    Scaffold(
        modifier = Modifier.fillMaxSize().background(OtoColors.Asphalt).systemBarsPadding(),
        containerColor = OtoColors.Asphalt,
        topBar = { TopHudBar(ui.save, ui.statusBanner, holder::clearBanner) },
        bottomBar = {
            NavigationBar(containerColor = OtoColors.Surface, tonalElevation = 0.dp) {
                tabs.forEach { (tab, icon) ->
                    NavigationBarItem(
                        selected = ui.activeTab == tab,
                        onClick = { holder.closeInspection(); holder.closeAuction(); holder.selectTab(tab) },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OtoColors.Gold, selectedTextColor = OtoColors.Gold,
                            indicatorColor = OtoColors.GoldDim, unselectedIconColor = OtoColors.TextMuted,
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
                    listing.car, "İlan Fiyatı", listing.askingPrice, true,
                    "${listing.sellerName} (${listing.archetype.label})", holder::closeInspection,
                    { holder.performInspectionOnListing(listing.id) },
                    { holder.startBuyNegotiation(listing.id) }, { holder.buyListingInstant(listing.id) }
                )
                owned != null -> InspectionScreen(
                    owned, "Tahmini Değer",
                    EconomyEngine.calculateFairMarketValue(owned, ui.save.season, ui.save.activeEvent, !owned.inspected),
                    false, null, holder::closeInspection, { holder.performInspectionOnOwned(owned.uid) }
                )
                ui.activeTab == NavTab.GALERI -> ShowroomScreen(
                    ui.save, holder::endDay, { holder.selectTab(NavTab.PAZAR) }, holder::openOwnedInspection,
                    { id -> holder.selectWorkshopCar(id); holder.selectTab(NavTab.SANAYI) }, holder::openSellSheet
                )
                ui.activeTab == NavTab.PAZAR -> MarketScreen(
                    ui.save, ui.marketChannel, holder::selectMarketChannel, holder::openListingDetail,
                    holder::buyListingInstant, holder::startBuyNegotiation, holder::startNewAuction, holder::fulfillVipOrder
                )
                ui.activeTab == NavTab.SANAYI -> WorkshopScreen(
                    ui.save, ui.selectedWorkshopCarId, holder::selectWorkshopCar, holder::applyWorkshopMod
                )
                else -> CareerScreen(
                    ui.save, ui.snapshotDays, holder::upgradeTier, holder::takeLoan, holder::hireSalesAdvisor,
                    holder::openDistrictBranch, holder::buyFleetUnit, holder::restoreSnapshot, holder::resetCareer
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
