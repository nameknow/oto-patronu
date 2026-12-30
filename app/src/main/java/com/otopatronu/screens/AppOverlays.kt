package com.otopatronu.screens

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.otopatronu.engine.GameStateHolder
import com.otopatronu.engine.GameUiState
import com.otopatronu.theme.OtoColors

@Composable
fun AppOverlays(
    ui: GameUiState,
    holder: GameStateHolder
) {
    val inspectSheetListing = ui.inspectionSheetListingId?.let { id ->
        ui.save.listings.firstOrNull { it.id == id }
    }
    if (inspectSheetListing != null) {
        StepwiseInspectionSheet(
            save = ui.save,
            listing = inspectSheetListing,
            ownedEquipment = ui.ownedEquipment,
            unlockedSkills = ui.unlockedSkills,
            onRunCheck = { holder.runStepwiseCheck(inspectSheetListing.id, it) },
            onRunProPackage = { holder.runProInspection(inspectSheetListing.id, it) },
            onProceedToNegotiation = { holder.startBuyNegotiation(inspectSheetListing.id) },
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
            hasTowTruck = "cekici" in ui.ownedEquipment,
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

    if (ui.save.crisisActive && !ui.crisisSheetDismissed) {
        CrisisRescueSheet(
            save = ui.save,
            onSelectOption = holder::resolveCrisis,
            onDismiss = holder::handleBackPress
        )
    }

    if (ui.showReturnToMenuDialog) {
        AlertDialog(
            onDismissRequest = holder::dismissReturnToMenuDialog,
            containerColor = OtoColors.Surface,
            titleContentColor = OtoColors.TextPrimary,
            textContentColor = OtoColors.TextSecondary,
            title = { Text("Ana Menüye Dön", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Kariyerin otomatik kaydedilir. Ana Menüye dönmek istiyor musun?") },
            confirmButton = {
                Button(
                    onClick = holder::confirmReturnToMenu,
                    colors = ButtonDefaults.buttonColors(containerColor = OtoColors.Gold, contentColor = OtoColors.Asphalt)
                ) { Text("Ana Menüye Dön", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = holder::dismissReturnToMenuDialog) {
                    Text("Oyunda Kal", color = OtoColors.TextSecondary)
                }
            }
        )
    }
}
