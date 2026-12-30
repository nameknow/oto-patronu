package com.otopatronu.engine

import com.otopatronu.data.*
import kotlin.random.Random

internal class ListingCallDelegate(
    private val getUi: () -> GameUiState,
    private val updateUi: ((GameUiState) -> GameUiState) -> Unit,
    private val persist: (GameSaveState, Boolean, String?, SoldCarRecord?) -> Unit,
    private val haptic: (Boolean) -> Unit
) {
    fun openCall(listingId: String) {
        val state = getUi().save
        val updated = state.listings.map { if (it.id == listingId) SellerCallEngine.ensureCallStarted(it) else it }
        updateUi { it.copy(save = state.copy(listings = updated), callingListingId = listingId) }
    }

    fun askTopic(listingId: String, topic: CallTopic) {
        val state = getUi().save
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        val res = SellerCallEngine.askTopic(listing, topic)
        persist(state.copy(listings = state.listings.map { if (it.id == listingId) res.listing else it }), false, res.banner, null)
    }

    fun sendTalk(listingId: String, option: TalkOption) {
        val state = getUi().save
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        val res = SellerCallEngine.sendTalk(listing, option)
        persist(state.copy(listings = state.listings.map { if (it.id == listingId) res.listing else it }), false, res.banner, null)
        if (res.unlockedHint) haptic(false)
    }

    fun scheduleMeeting(listingId: String) {
        val state = getUi().save
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        val updated = SellerCallEngine.scheduleMeeting(listing)
        persist(state.copy(listings = state.listings.map { if (it.id == listingId) updated else it }), false, "Görüşme ayarlandı! Görüşmeler sekmesinden takip edebilirsin.", null)
    }

    fun cancelMeeting(listingId: String) {
        val state = getUi().save
        val updated = state.listings.map { if (it.id == listingId) it.copy(scheduled = false) else it }
        persist(state.copy(listings = updated), false, "Görüşmeden vazgeçildi.", null)
    }

    fun runStepwiseCheck(listingId: String, check: InspectionCheck) {
        val ui = getUi()
        val listing = ui.save.listings.firstOrNull { it.id == listingId } ?: return
        if (!InspectionEngine.isCheckUnlocked(check, ui.ownedEquipment, ui.unlockedSkills)) {
            updateUi { it.copy(statusBanner = "Gerekli: ${InspectionEngine.requirementLabel(check)}") }
            return
        }
        val res = InspectionEngine.runStepwiseCheck(listing, check, ui.ownedEquipment, ui.unlockedSkills)
        persist(ui.save.copy(listings = ui.save.listings.map { if (it.id == listingId) res.updatedListing else it }), false, res.summary, null)
        haptic(res.caughtNewLie)
    }

    fun runProInspection(listingId: String, pkg: ProInspectionPackage) {
        val state = getUi().save
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        if (!listing.car.canInspect) {
            updateUi { it.copy(statusBanner = "Bu araçta ekspertiz izni yok.") }
            return
        }
        val fee = InspectionEngine.packageFee(listing.car, pkg, state.activeEvent)
        if (state.cash < fee) {
            updateUi { it.copy(statusBanner = "Bu ekspertiz paketi için yeterli nakit yok.") }
            return
        }
        val res = InspectionEngine.runProInspection(listing, pkg, state.activeEvent)
        val updatedListings = state.listings.map { if (it.id == listingId) res.updatedListing else it }
        persist(state.copy(cash = state.cash - res.playerPaidFee, listings = updatedListings), false, res.summary, null)
        haptic(res.sellerPaidByLieRule)
    }
}

internal class CareerActionDelegate(
    private val getUi: () -> GameUiState,
    private val updateUi: ((GameUiState) -> GameUiState) -> Unit,
    private val persist: (GameSaveState, Boolean, String?, SoldCarRecord?) -> Unit,
    private val haptic: (Boolean) -> Unit,
    private val rng: Random
) {
    fun upgradeTier() {
        val state = getUi().save
        val next = CareerProgression.nextTier(state.tier) ?: return
        if (!CareerProgression.canUpgrade(state)) {
            updateUi { it.copy(statusBanner = "Kademe şartları henüz sağlanmadı.") }
            return
        }
        persist(state.copy(cash = state.cash - next.upgradeCost, tier = next, newsFeed = (listOf("Yeni kademe: ${next.title}") + state.newsFeed).take(12)), true, "Tebrikler: ${next.title}", null)
        haptic(true)
    }

    fun takeLoan(offer: LoanOffer) =
        persist(CareerProgression.applyLoan(getUi().save, offer), false, "${offer.label} hesabına yattı.", null)

    fun hireSalesAdvisor() {
        val state = getUi().save
        if (state.tier.level < 3 || state.cash < CareerProgression.SALES_ADVISOR_HIRE_COST) {
            updateUi { it.copy(statusBanner = "Danışman için nakit veya seviye yetersiz.") }
            return
        }
        persist(state.copy(cash = state.cash - CareerProgression.SALES_ADVISOR_HIRE_COST, staff = state.staff.copy(salesAdvisors = state.staff.salesAdvisors + 1)), false, "Satış danışmanı işe alındı.", null)
    }

    fun openDistrictBranch() {
        val state = getUi().save
        if (state.tier.level < 5 || state.cash < CareerProgression.BRANCH_COST) {
            updateUi { it.copy(statusBanner = "Şube için İmparatorluk seviyesi ve nakit gerekli.") }
            return
        }
        persist(state.copy(cash = state.cash - CareerProgression.BRANCH_COST, staff = state.staff.copy(branches = state.staff.branches + 1)), false, "Yeni ilçe şubesi açıldı.", null)
    }

    fun buyFleetUnit() {
        val state = getUi().save
        if (state.tier.level < 5 || state.cash < CareerProgression.FLEET_UNIT_COST) {
            updateUi { it.copy(statusBanner = "Filo aracı için İmparatorluk seviyesi ve nakit gerekli.") }
            return
        }
        persist(state.copy(cash = state.cash - CareerProgression.FLEET_UNIT_COST, staff = state.staff.copy(fleetUnits = state.staff.fleetUnits + 1)), false, "Filo kiralama aracı eklendi.", null)
    }

    fun resolveCrisis(option: CrisisOption) =
        persist(CareerProgression.applyCrisisRescue(getUi().save, option, rng), true, "${option.label} uygulandı.", null)
}
