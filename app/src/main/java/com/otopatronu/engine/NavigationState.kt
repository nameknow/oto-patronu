package com.otopatronu.engine

enum class MainMenuRoute {
    MAIN_MENU,
    CREATE_CAREER,
    SETTINGS,
    HOW_TO_PLAY,
    ABOUT
}

enum class GameTab(val label: String) {
    DUKKAN("Dükkân"),
    SARISITE("SarıSite"),
    IHALE("İhale"),
    GARAJ("Garaj"),
    GELISIM("Gelişim"),
    MAGAZA("Mağaza")
}

sealed class GameRoute {
    data class ListingDetail(val listingId: String) : GameRoute()
    data class OwnedInspection(val carUid: String) : GameRoute()
    data class Workshop(val carUid: String? = null) : GameRoute()
    data object Auction : GameRoute()
}

sealed class AppRealm {
    data class MainMenu(val route: MainMenuRoute = MainMenuRoute.MAIN_MENU) : AppRealm()
    data class InGame(
        val activeTab: GameTab = GameTab.DUKKAN,
        val backStack: List<GameRoute> = emptyList()
    ) : AppRealm()
}

data class NavigationBackResult(
    val nextState: GameUiState,
    val shouldExitApp: Boolean = false
)

object NavigationReducer {
    fun currentGameRoute(realm: AppRealm): GameRoute? =
        (realm as? AppRealm.InGame)?.backStack?.lastOrNull()

    fun openMainMenu(ui: GameUiState, route: MainMenuRoute = MainMenuRoute.MAIN_MENU): GameUiState =
        ui.copy(
            realm = AppRealm.MainMenu(route),
            inspectionSheetListingId = null,
            callingListingId = null,
            sellingCarId = null,
            activeNegotiation = null,
            activeAuction = null,
            dailyRecap = null,
            liveNotification = null,
            showReturnToMenuDialog = false,
            showExitAppDialog = false
        )

    fun enterGame(ui: GameUiState, tab: GameTab = GameTab.DUKKAN): GameUiState =
        ui.copy(
            realm = AppRealm.InGame(activeTab = tab, backStack = emptyList()),
            showReturnToMenuDialog = false,
            showExitAppDialog = false,
            crisisSheetDismissed = false
        )

    fun selectTab(ui: GameUiState, tab: GameTab): GameUiState {
        val inGame = ui.realm as? AppRealm.InGame ?: return ui
        val defaultWorkshop = if (ui.selectedWorkshopCarId == null) {
            ui.save.inventory.firstOrNull()?.uid
        } else {
            ui.selectedWorkshopCarId
        }
        return ui.copy(
            realm = inGame.copy(activeTab = tab, backStack = emptyList()),
            activeAuction = null,
            inspectionSheetListingId = null,
            callingListingId = null,
            sellingCarId = null,
            selectedWorkshopCarId = defaultWorkshop,
            statusBanner = null
        )
    }

    fun pushGameRoute(ui: GameUiState, route: GameRoute): GameUiState {
        val inGame = ui.realm as? AppRealm.InGame ?: return ui
        val filtered = inGame.backStack.filterNot { it == route }
        return ui.copy(
            realm = inGame.copy(backStack = filtered + route),
            liveNotification = null
        )
    }

    fun popGameRoute(ui: GameUiState): GameUiState {
        val inGame = ui.realm as? AppRealm.InGame ?: return ui
        if (inGame.backStack.isEmpty()) return ui
        val popped = inGame.backStack.last()
        val remaining = inGame.backStack.dropLast(1)
        return ui.copy(
            realm = inGame.copy(backStack = remaining),
            activeAuction = if (popped is GameRoute.Auction) null else ui.activeAuction,
            inspectionSheetListingId = if (popped is GameRoute.ListingDetail) null else ui.inspectionSheetListingId,
            callingListingId = if (popped is GameRoute.ListingDetail) null else ui.callingListingId
        )
    }

    fun handleBack(ui: GameUiState): NavigationBackResult {
        // Priority 1: Confirmation dialogs
        if (ui.showExitAppDialog) {
            return NavigationBackResult(ui.copy(showExitAppDialog = false))
        }
        if (ui.showReturnToMenuDialog) {
            return NavigationBackResult(ui.copy(showReturnToMenuDialog = false))
        }

        // Priority 2: Topmost in-game overlay/sheet (mirrors AppOverlays draw order)
        if (ui.realm is AppRealm.InGame) {
            if (ui.save.crisisActive && !ui.crisisSheetDismissed) {
                return NavigationBackResult(ui.copy(crisisSheetDismissed = true))
            }
            if (ui.dailyRecap != null) {
                return NavigationBackResult(ui.copy(dailyRecap = null))
            }
            if (ui.activeNegotiation != null) {
                return NavigationBackResult(ui.copy(activeNegotiation = null))
            }
            if (ui.sellingCarId != null) {
                return NavigationBackResult(ui.copy(sellingCarId = null))
            }
            if (ui.callingListingId != null) {
                return NavigationBackResult(ui.copy(callingListingId = null))
            }
            if (ui.inspectionSheetListingId != null) {
                return NavigationBackResult(ui.copy(inspectionSheetListingId = null))
            }
        }

        // Priority 3: Realm stack & root transitions
        return when (val realm = ui.realm) {
            is AppRealm.InGame -> when {
                realm.backStack.isNotEmpty() -> NavigationBackResult(popGameRoute(ui))
                realm.activeTab != GameTab.DUKKAN -> NavigationBackResult(
                    ui.copy(realm = realm.copy(activeTab = GameTab.DUKKAN, backStack = emptyList()))
                )
                else -> NavigationBackResult(ui.copy(showReturnToMenuDialog = true))
            }

            is AppRealm.MainMenu -> when {
                realm.route != MainMenuRoute.MAIN_MENU -> NavigationBackResult(
                    ui.copy(realm = AppRealm.MainMenu(MainMenuRoute.MAIN_MENU))
                )
                else -> NavigationBackResult(ui.copy(showExitAppDialog = true))
            }
        }
    }
}
