package com.otopatronu

import com.otopatronu.engine.AppRealm
import com.otopatronu.engine.GameRoute
import com.otopatronu.engine.GameStateHolder
import com.otopatronu.engine.GameTab
import com.otopatronu.engine.MainMenuRoute
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class NavigationBackStackTest {

    private fun createHolder(
        storage: InMemoryGameStorage = InMemoryGameStorage(),
        seed: Int = 42
    ): GameStateHolder = GameStateHolder(
        storage = storage,
        progressStorage = InMemoryProgressStorage(),
        settingsStorage = InMemorySettingsStorage(),
        ioDispatcher = Dispatchers.Unconfined,
        mainDispatcher = Dispatchers.Unconfined,
        rng = Random(seed)
    )

    @Test
    fun mainMenuToGameToMainMenuPreservesCareerState() {
        val storage = InMemoryGameStorage()
        val holder = createHolder(storage)

        assertEquals(AppRealm.MainMenu(MainMenuRoute.MAIN_MENU), holder.uiState.value.realm)
        assertFalse(holder.uiState.value.save.initialized)

        holder.startNewCareer("Deniz", "Bosphorus Galeri")
        assertEquals(AppRealm.InGame(GameTab.DUKKAN, emptyList()), holder.uiState.value.realm)
        assertTrue(holder.uiState.value.save.initialized)
        val cashInGame = holder.uiState.value.save.cash
        val dayInGame = holder.uiState.value.save.day

        // Return to Main Menu via confirmation flow
        holder.requestReturnToMenu()
        assertTrue(holder.uiState.value.showReturnToMenuDialog)
        holder.confirmReturnToMenu()

        assertEquals(AppRealm.MainMenu(MainMenuRoute.MAIN_MENU), holder.uiState.value.realm)
        assertTrue("Career must remain saved on Main Menu", holder.uiState.value.save.initialized)
        assertEquals("Bosphorus Galeri", holder.uiState.value.save.galleryName)
        assertEquals("Deniz", holder.uiState.value.save.playerName)
        assertEquals(cashInGame, holder.uiState.value.save.cash)
        assertEquals(dayInGame, holder.uiState.value.save.day)

        // Continue returns directly to saved career
        holder.continueCareer()
        assertEquals(AppRealm.InGame(GameTab.DUKKAN, emptyList()), holder.uiState.value.realm)
        assertEquals("Bosphorus Galeri", holder.uiState.value.save.galleryName)
    }

    @Test
    fun backPressUnwindsOneStepFromNegotiationToListingDetailToMarketToGalleryToMenuDialog() {
        val holder = createHolder()
        holder.startNewCareer("Kaan", "Anadolu Oto")
        val listing = holder.uiState.value.save.listings.first()

        // Navigate: Galeri -> SarıSite -> Araç Detayı -> Pazarlık
        holder.selectTab(GameTab.SARISITE)
        holder.openListingDetail(listing.id)
        holder.startBuyNegotiation(listing.id)

        assertNotNull(holder.uiState.value.activeNegotiation)
        assertEquals(
            AppRealm.InGame(GameTab.SARISITE, listOf(GameRoute.ListingDetail(listing.id))),
            holder.uiState.value.realm
        )

        // Back #1: Pazarlık overlay -> Araç Detayı
        assertFalse(holder.handleBackPress())
        assertNull("Back #1 must close negotiation sheet", holder.uiState.value.activeNegotiation)
        assertEquals(
            AppRealm.InGame(GameTab.SARISITE, listOf(GameRoute.ListingDetail(listing.id))),
            holder.uiState.value.realm
        )

        // Back #2: Araç Detayı -> SarıSite
        assertFalse(holder.handleBackPress())
        assertEquals(
            AppRealm.InGame(GameTab.SARISITE, emptyList()),
            holder.uiState.value.realm
        )

        // Back #3: SarıSite -> Galeri (DUKKAN)
        assertFalse(holder.handleBackPress())
        assertEquals(
            AppRealm.InGame(GameTab.DUKKAN, emptyList()),
            holder.uiState.value.realm
        )

        // Back #4: Galeri root -> Return-to-MainMenu confirmation dialog (must not exit app)
        assertFalse(holder.handleBackPress())
        assertTrue(holder.uiState.value.showReturnToMenuDialog)

        // Confirm returning to Main Menu
        holder.confirmReturnToMenu()
        assertEquals(AppRealm.MainMenu(MainMenuRoute.MAIN_MENU), holder.uiState.value.realm)
        assertTrue(holder.uiState.value.save.initialized)
    }

    @Test
    fun backPressClosesTopmostOverlayFirstBeforePoppingScreen() {
        val holder = createHolder()
        holder.startNewCareer("Kaan", "Anadolu Oto")
        val listing = holder.uiState.value.save.listings.first()

        holder.selectTab(GameTab.SARISITE)
        holder.openListingDetail(listing.id)
        holder.openStepwiseInspection(listing.id)
        holder.openSellerCall(listing.id)

        // SellerCall is drawn above StepwiseInspection; Back #1 closes SellerCall only
        assertFalse(holder.handleBackPress())
        assertNull(holder.uiState.value.callingListingId)
        assertEquals(listing.id, holder.uiState.value.inspectionSheetListingId)

        // Back #2 closes StepwiseInspection, staying on ListingDetail
        assertFalse(holder.handleBackPress())
        assertNull(holder.uiState.value.inspectionSheetListingId)
        assertEquals(
            AppRealm.InGame(GameTab.SARISITE, listOf(GameRoute.ListingDetail(listing.id))),
            holder.uiState.value.realm
        )
    }

    @Test
    fun backPressInMainMenuSubScreensReturnsToMainMenuAndRootOpensExitDialog() {
        val holder = createHolder()

        for (subRoute in listOf(
            MainMenuRoute.CREATE_CAREER,
            MainMenuRoute.SETTINGS,
            MainMenuRoute.HOW_TO_PLAY,
            MainMenuRoute.ABOUT
        )) {
            holder.openMainMenuRoute(subRoute)
            assertEquals(AppRealm.MainMenu(subRoute), holder.uiState.value.realm)
            assertFalse(holder.handleBackPress())
            assertEquals(AppRealm.MainMenu(MainMenuRoute.MAIN_MENU), holder.uiState.value.realm)
        }

        // Pressing Back on Main Menu root opens Exit confirmation instead of immediate exit
        assertFalse(holder.handleBackPress())
        assertTrue(holder.uiState.value.showExitAppDialog)

        // Pressing Back while Exit dialog is open dismisses the dialog
        assertFalse(holder.handleBackPress())
        assertFalse(holder.uiState.value.showExitAppDialog)
    }

    @Test
    fun workshopAndOwnedInspectionBackReturnsToGarageThenShowroom() {
        val holder = createHolder()
        holder.startNewCareer("Kaan", "Anadolu Oto")
        val cheap = holder.uiState.value.save.listings.minBy { it.askingPrice }
        holder.buyListingInstant(cheap.id)
        val carUid = holder.uiState.value.save.inventory.first().uid

        holder.selectTab(GameTab.GARAJ)
        holder.openWorkshop(carUid)
        assertEquals(AppRealm.InGame(GameTab.GARAJ, listOf(GameRoute.Workshop(carUid))), holder.uiState.value.realm)

        // Back #1 -> Garage
        assertFalse(holder.handleBackPress())
        assertEquals(AppRealm.InGame(GameTab.GARAJ, emptyList()), holder.uiState.value.realm)

        // Open OwnedInspection -> Back returns to Garage -> Back returns to DUKKAN
        holder.openOwnedInspection(carUid)
        assertFalse(holder.handleBackPress())
        assertEquals(AppRealm.InGame(GameTab.GARAJ, emptyList()), holder.uiState.value.realm)
        assertFalse(holder.handleBackPress())
        assertEquals(AppRealm.InGame(GameTab.DUKKAN, emptyList()), holder.uiState.value.realm)
    }
}
