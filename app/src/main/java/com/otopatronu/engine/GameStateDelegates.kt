package com.otopatronu.engine

import com.otopatronu.data.*
import kotlin.random.Random

internal class ListingCallDelegate(
    private val getUi: () -> GameUiState,
    private val updateUi: ((GameUiState) -> GameUiState) -> Unit,
    private val persist: (GameSaveState, Boolean, String?, SoldCarRecord?, SoundEvent?) -> Unit,
    private val feedback: (Boolean, SoundEvent) -> Unit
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
        persist(
            state.copy(listings = state.listings.map { if (it.id == listingId) res.listing else it }),
            false,
            res.banner,
            null,
            SoundEvent.CLICK
        )
    }

    fun sendTalk(listingId: String, option: TalkOption) {
        val state = getUi().save
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        val res = SellerCallEngine.sendTalk(listing, option)
        persist(
            state.copy(listings = state.listings.map { if (it.id == listingId) res.listing else it }),
            false,
            res.banner,
            null,
            if (res.unlockedHint) SoundEvent.INSPECTION_ALERT else SoundEvent.CLICK
        )
        if (res.unlockedHint) feedback(false, SoundEvent.INSPECTION_ALERT)
    }

    fun scheduleMeeting(listingId: String) {
        val state = getUi().save
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        val updated = SellerCallEngine.scheduleMeeting(listing)
        persist(
            state.copy(listings = state.listings.map { if (it.id == listingId) updated else it }),
            false,
            "Görüşme ayarlandı! Görüşmeler sekmesinden takip edebilirsin.",
            null,
            SoundEvent.CLICK
        )
    }

    fun cancelMeeting(listingId: String) {
        val state = getUi().save
        val updated = state.listings.map { if (it.id == listingId) it.copy(scheduled = false) else it }
        persist(state.copy(listings = updated), false, "Görüşmeden vazgeçildi.", null, SoundEvent.CLICK)
    }

    fun runStepwiseCheck(listingId: String, check: InspectionCheck) {
        val ui = getUi()
        val listing = ui.save.listings.firstOrNull { it.id == listingId } ?: return
        if (!InspectionEngine.isCheckUnlocked(check, ui.ownedEquipment, ui.unlockedSkills)) {
            updateUi { it.copy(statusBanner = "Gerekli: ${InspectionEngine.requirementLabel(check)}") }
            feedback(false, SoundEvent.ERROR)
            return
        }
        val res = InspectionEngine.runStepwiseCheck(listing, check, ui.ownedEquipment, ui.unlockedSkills)
        persist(
            ui.save.copy(listings = ui.save.listings.map { if (it.id == listingId) res.updatedListing else it }),
            false,
            res.summary,
            null,
            if (res.caughtNewLie) SoundEvent.INSPECTION_ALERT else SoundEvent.CLICK
        )
        feedback(res.caughtNewLie, if (res.caughtNewLie) SoundEvent.INSPECTION_ALERT else SoundEvent.CLICK)
    }

    fun runProInspection(listingId: String, pkg: ProInspectionPackage) {
        val state = getUi().save
        val listing = state.listings.firstOrNull { it.id == listingId } ?: return
        if (!listing.car.canInspect) {
            updateUi { it.copy(statusBanner = "Bu araçta ekspertiz izni yok.") }
            feedback(false, SoundEvent.ERROR)
            return
        }
        val fee = InspectionEngine.packageFee(listing.car, pkg, state.activeEvent)
        if (state.cash < fee) {
            updateUi { it.copy(statusBanner = "Bu ekspertiz paketi için yeterli nakit yok.") }
            feedback(false, SoundEvent.ERROR)
            return
        }
        val res = InspectionEngine.runProInspection(listing, pkg, state.activeEvent)
        val updatedListings = state.listings.map { if (it.id == listingId) res.updatedListing else it }
        persist(
            state.copy(cash = state.cash - res.playerPaidFee, listings = updatedListings),
            false,
            res.summary,
            null,
            SoundEvent.INSPECTION_ALERT
        )
        feedback(res.sellerPaidByLieRule, SoundEvent.INSPECTION_ALERT)
    }
}

internal class CareerActionDelegate(
    private val getUi: () -> GameUiState,
    private val updateUi: ((GameUiState) -> GameUiState) -> Unit,
    private val persist: (GameSaveState, Boolean, String?, SoldCarRecord?, SoundEvent?) -> Unit,
    private val feedback: (Boolean, SoundEvent) -> Unit,
    private val rng: Random
) {
    fun upgradeTier() {
        val state = getUi().save
        val next = CareerProgression.nextTier(state.tier) ?: return
        if (!CareerProgression.canUpgrade(state)) {
            updateUi { it.copy(statusBanner = "Kademe şartları henüz sağlanmadı.") }
            feedback(false, SoundEvent.ERROR)
            return
        }
        persist(
            state.copy(
                cash = state.cash - next.upgradeCost,
                tier = next,
                newsFeed = (listOf("Yeni kademe: ${next.title}") + state.newsFeed).take(12)
            ),
            true,
            "Tebrikler: ${next.title}",
            null,
            SoundEvent.DEAL_SUCCESS
        )
        feedback(true, SoundEvent.DEAL_SUCCESS)
    }

    fun takeLoan(offer: LoanOffer) = persist(
        CareerProgression.applyLoan(getUi().save, offer),
        false,
        "${offer.label} hesabına yattı.",
        null,
        SoundEvent.DEAL_SUCCESS
    )

    fun hireSalesAdvisor() {
        val state = getUi().save
        if (state.tier.level < 3 || state.cash < CareerProgression.SALES_ADVISOR_HIRE_COST) {
            updateUi { it.copy(statusBanner = "Danışman için nakit veya seviye yetersiz.") }
            feedback(false, SoundEvent.ERROR)
            return
        }
        persist(
            state.copy(
                cash = state.cash - CareerProgression.SALES_ADVISOR_HIRE_COST,
                staff = state.staff.copy(salesAdvisors = state.staff.salesAdvisors + 1)
            ),
            false,
            "Satış danışmanı işe alındı.",
            null,
            SoundEvent.DEAL_SUCCESS
        )
    }

    fun openDistrictBranch() {
        val state = getUi().save
        if (state.tier.level < 5 || state.cash < CareerProgression.BRANCH_COST) {
            updateUi { it.copy(statusBanner = "Şube için İmparatorluk seviyesi ve nakit gerekli.") }
            feedback(false, SoundEvent.ERROR)
            return
        }
        persist(
            state.copy(
                cash = state.cash - CareerProgression.BRANCH_COST,
                staff = state.staff.copy(branches = state.staff.branches + 1)
            ),
            false,
            "Yeni ilçe şubesi açıldı.",
            null,
            SoundEvent.DEAL_SUCCESS
        )
    }

    fun buyFleetUnit() {
        val state = getUi().save
        if (state.tier.level < 5 || state.cash < CareerProgression.FLEET_UNIT_COST) {
            updateUi { it.copy(statusBanner = "Filo aracı için İmparatorluk seviyesi ve nakit gerekli.") }
            feedback(false, SoundEvent.ERROR)
            return
        }
        persist(
            state.copy(
                cash = state.cash - CareerProgression.FLEET_UNIT_COST,
                staff = state.staff.copy(fleetUnits = state.staff.fleetUnits + 1)
            ),
            false,
            "Filo kiralama aracı eklendi.",
            null,
            SoundEvent.DEAL_SUCCESS
        )
    }

    fun resolveCrisis(option: CrisisOption) {
        updateUi { it.copy(crisisSheetDismissed = false) }
        persist(
            CareerProgression.applyCrisisRescue(getUi().save, option, rng),
            true,
            "${option.label} uygulandı.",
            null,
            SoundEvent.DEAL_SUCCESS
        )
    }
}
