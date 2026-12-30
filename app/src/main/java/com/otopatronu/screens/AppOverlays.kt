package com.otopatronu.screens

import androidx.compose.runtime.Composable
import com.otopatronu.engine.GameStateHolder
import com.otopatronu.engine.GameUiState

@Composable
fun AppOverlays(
    ui: GameUiState,
    holder: GameStateHolder,
    ownedEquipment: Set<String>,
    unlockedSkills: Set<String>
) {
    val inspectSheetListing = ui.inspectionSheetListingId?.let { id ->
        ui.save.listings.firstOrNull { it.id == id }
    }
    if (inspectSheetListing != null) {
        StepwiseInspectionSheet(
            save = ui.save,
            listing = inspectSheetListing,
            ownedEquipment = ownedEquipment,
            unlockedSkills = unlockedSkills,
            onRunCheck = { holder.runStepwiseCheck(inspectSheetListing.id, it) },
            onRunProPackage = { holder.runProInspection(inspectSheetListing.id, it) },
            onDismiss = holder::closeStepwiseInspection
        )
    }

    val callingListing = ui.callingListingId?.let { id ->
        ui.save.listings.firstOrNull { it.id == id }
    }
    if (callingListing != null) {
        SellerCallSheet(
            listing = callingListing,
            onAskTopic = { holder.askSellerCallTopic(callingListing.id, it) },
            onSendTalk = { holder.sendSellerTalk(callingListing.id, it) },
            onScheduleMeeting = { holder.scheduleMeeting(callingListing.id) },
            onGoNegotiate = { holder.startBuyNegotiation(callingListing.id) },
            onDismiss = holder::closeSellerCall
        )
    }

    val sellCar = ui.sellingCarId?.let { id -> ui.save.inventory.firstOrNull { it.uid == id } }
    if (sellCar != null) {
        SellOfferSheet(
            car = sellCar,
            offers = ui.save.buyerOffers.filter { it.carUid == sellCar.uid },
            season = ui.save.season,
            activeEvent = ui.save.activeEvent,
            onDismiss = holder::closeSellSheet,
            onListForSale = { price, hide -> holder.listCarForSale(sellCar.uid, price, hide) },
            onNegotiateOffer = { offerId, hide -> holder.startSellNegotiation(sellCar.uid, offerId, hide) },
            onAcceptOfferInstant = { offerId, hide -> holder.acceptSellOfferInstant(sellCar.uid, offerId, hide) }
        )
    }

    val negotiation = ui.activeNegotiation
    if (negotiation != null) {
        NegotiationSheet(
            save = ui.save,
            session = negotiation,
            hasTowTruck = "cekici" in ownedEquipment,
            onDrinkTea = holder::drinkNegotiationTea,
            onPresentEvidence = holder::presentNegotiationEvidence,
            onAttemptBluff = holder::attemptNegotiationBluff,
            onPresentFlaw = holder::presentNegotiationFlaw,
            onPresentStrength = holder::presentNegotiationStrength,
            onSubmitOffer = holder::submitNegotiationOffer,
            onAcceptCurrent = holder::acceptCurrentNegotiation,
            onConfirmBuyDeal = holder::confirmBuyDeal,
            onClose = holder::closeNegotiation
        )
    }

    val recap = ui.dailyRecap
    if (recap != null) {
        DailyRecapSheet(
            recap = recap,
            onDismiss = holder::dismissDailyRecap
        )
    }

    if (ui.save.crisisActive) {
        CrisisRescueSheet(
            save = ui.save,
            onSelectOption = holder::resolveCrisis
        )
    }
}
