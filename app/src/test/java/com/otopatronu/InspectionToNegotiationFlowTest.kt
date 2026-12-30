package com.otopatronu

import com.otopatronu.data.*
import com.otopatronu.engine.*
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class InspectionToNegotiationFlowTest {

    private fun flawedListing(): MarketListing {
        val actualParts = PartZone.entries.associateWith { zone ->
            when (zone) {
                PartZone.KAPUT -> PartCondition.DEGISEN
                PartZone.SAG_YAN -> PartCondition.BOYALI
                PartZone.SASE -> PartCondition.ISLEMLI
                PartZone.SANZIMAN -> PartCondition.ISLEMLI
                else -> PartCondition.ORIJINAL
            }
        }
        val disclosedParts = PartZone.entries.associateWith { PartCondition.ORIJINAL }
        val car = CarInstance(
            uid = "flaw_car_1",
            specId = CarCatalog.allSpecs.first().id,
            brand = "Anadolu",
            model = "Klio",
            segment = VehicleSegment.EKONOMI,
            year = 2020,
            fuel = FuelType.BENZIN,
            transmission = TransmissionType.MANUEL,
            engineDesc = "1.4 Benzin",
            colorHex = 0xFFE5E7EBL,
            colorName = "Beyaz",
            disclosedKm = 70_000,
            actualKm = 185_000,
            disclosedTramer = 0L,
            actualTramer = 68_000L,
            disclosedParts = disclosedParts,
            actualParts = actualParts,
            hiddenFlaws = listOf(
                HiddenFlawType.KM_DUSURULMUS,
                HiddenFlawType.SASE_ISLEMLI,
                HiddenFlawType.SANZIMAN_ARIZASI,
                HiddenFlawType.YUKSEK_TRAMER
            ),
            inspected = false,
            canInspect = true,
            inspectionFee = 8_000L,
            storyTags = listOf(CarStoryTag.TAKSIDEN_CIKMA)
        )
        val claims = ClaimEngine.buildInitialClaims(car, PersonaType.GALERI_KURDU, Random(7))
        return MarketListing(
            id = "lst_flaw_1",
            car = car,
            askingPrice = 240_000L,
            sellerName = "Test Satıcı",
            archetype = SellerArchetype.ACILCI,
            expiresOnDay = 3,
            note = "Hatasız boyasız",
            persona = PersonaType.GALERI_KURDU,
            claims = claims
        )
    }

    @Test
    fun uninspectedListingNeverLeaksHiddenFlawsOrPaintedPartsToNegotiation() {
        val listing = flawedListing()
        val session = NegotiationEngine.startBuySession(listing, reputation = 4.0)

        assertTrue("Uninspected car must have zero flaw arguments", session.availableFlaws.isEmpty())
        assertEquals(0, session.evidenceCount)

        // Asking KM question before inspection must NOT catch a lie
        val afterAsk = NegotiationEngine.askQuestion(session, "km")
        assertEquals(0, afterAsk.caughtLieCount)
    }

    @Test
    fun freeVisualCheckNeverLeaksKmChassisGearboxOrTramerToNegotiation() {
        val listing = flawedListing()
        val visual = InspectionEngine.runStepwiseCheck(
            listing = listing,
            check = InspectionCheck.GOZ,
            ownedEquipment = emptySet(),
            unlockedSkills = emptySet()
        )
        assertTrue(
            "Visual check must not reveal hidden KM/chassis/gearbox/tramer flaws",
            visual.updatedListing.car.revealedFlaws.isEmpty()
        )

        val session = NegotiationEngine.startBuySession(visual.updatedListing, reputation = 4.0)
        val keys = session.availableFlaws.map { it.key }.toSet()

        assertFalse("GOZ must never leak KM_DUSURULMUS", "flaw_KM_DUSURULMUS" in keys)
        assertFalse("GOZ must never leak SASE_ISLEMLI", "flaw_SASE_ISLEMLI" in keys)
        assertFalse("GOZ must never leak SANZIMAN_ARIZASI", "flaw_SANZIMAN_ARIZASI" in keys)
        assertFalse("GOZ must never leak YUKSEK_TRAMER", "flaw_YUKSEK_TRAMER" in keys)
        assertFalse("GOZ must never leak unverified tramer", "tramer" in keys)
        // Outer changed/painted panels seen visually ARE legitimately usable
        assertTrue("GOZ should spot outer changed panel", "parts_changed" in keys)
        assertTrue("GOZ should spot outer painted panel", "parts_painted" in keys)
    }

    @Test
    fun obdCheckRevealsOnlyKmFlawAndNothingElse() {
        val listing = flawedListing()
        val obd = InspectionEngine.runStepwiseCheck(
            listing = listing,
            check = InspectionCheck.OBD,
            ownedEquipment = setOf("obd_cihazi"),
            unlockedSkills = emptySet()
        )
        assertEquals(listOf(HiddenFlawType.KM_DUSURULMUS), obd.updatedListing.car.revealedFlaws)

        val session = NegotiationEngine.startBuySession(obd.updatedListing, reputation = 4.0)
        val keys = session.availableFlaws.map { it.key }.toSet()
        assertEquals(setOf("flaw_KM_DUSURULMUS"), keys)
        assertTrue("OBD should catch KM lie claim", session.evidenceCount >= 1)
    }

    @Test
    fun proBasicPackageTransfersOuterBodyAndKmFlawsWithoutLeakingChassisOrTramer() {
        val listing = flawedListing()
        val temel = InspectionEngine.runProInspection(listing, ProInspectionPackage.TEMEL, null)

        assertTrue("TEMEL must reveal KM tampering", HiddenFlawType.KM_DUSURULMUS in temel.updatedListing.car.revealedFlaws)
        assertFalse("TEMEL must not leak chassis", HiddenFlawType.SASE_ISLEMLI in temel.updatedListing.car.revealedFlaws)
        assertFalse("TEMEL must not leak tramer", HiddenFlawType.YUKSEK_TRAMER in temel.updatedListing.car.revealedFlaws)

        // Note: checksDone is empty and inspected is false, yet TEMEL findings MUST reach negotiation!
        val session = NegotiationEngine.startBuySession(temel.updatedListing, reputation = 4.0)
        val keys = session.availableFlaws.map { it.key }.toSet()
        assertTrue("TEMEL must transfer KM flaw to negotiation", "flaw_KM_DUSURULMUS" in keys)
        assertTrue("TEMEL must transfer outer changed panel", "parts_changed" in keys)
        assertFalse("TEMEL must not transfer chassis flaw", "flaw_SASE_ISLEMLI" in keys)
    }

    @Test
    fun proFullInspectionTransfersFlawsReducesPriceAndNegotiatedPriceDeterminesPurchasePrice() {
        val storage = InMemoryGameStorage()
        val holder = GameStateHolder(
            storage = storage,
            progressStorage = InMemoryProgressStorage(),
            settingsStorage = InMemorySettingsStorage(),
            ioDispatcher = Dispatchers.Unconfined,
            mainDispatcher = Dispatchers.Unconfined,
            rng = Random(17)
        )
        holder.startNewCareer("Kaan", "Ege Oto")

        // Inject our deterministic flawed listing into state so we can drive the full holder flow
        val targetListing = flawedListing()
        val seedState = holder.uiState.value.save.copy(
            cash = 400_000L,
            listings = listOf(targetListing) + holder.uiState.value.save.listings
        )
        storage.saveStateTransaction(seedState, saveDaySnapshot = true)
        val reloaded = GameStateHolder(
            storage = storage,
            progressStorage = InMemoryProgressStorage(),
            settingsStorage = InMemorySettingsStorage(),
            ioDispatcher = Dispatchers.Unconfined,
            mainDispatcher = Dispatchers.Unconfined,
            rng = Random(17)
        )
        reloaded.continueCareer()
        reloaded.selectTab(GameTab.SARISITE)
        reloaded.openListingDetail(targetListing.id)

        // Run Pro TAM inspection through holder
        reloaded.runProInspection(targetListing.id, ProInspectionPackage.TAM)
        val inspectedListing = reloaded.uiState.value.save.listings.first { it.id == targetListing.id }
        assertTrue(inspectedListing.car.inspected)
        assertEquals(4, inspectedListing.car.revealedFlaws.size)

        // Start negotiation -> present flaws -> accept -> confirm buy
        reloaded.startBuyNegotiation(targetListing.id)
        val initialCounter = reloaded.uiState.value.activeNegotiation!!.currentCounter
        val firstFlawKey = reloaded.uiState.value.activeNegotiation!!.availableFlaws.first().key
        reloaded.presentNegotiationFlaw(firstFlawKey)

        val discountedCounter = reloaded.uiState.value.activeNegotiation!!.currentCounter
        assertTrue("Presenting inspected flaw must lower counter price", discountedCounter < initialCounter)

        reloaded.acceptCurrentNegotiation()
        assertEquals(NegotiationStatus.ACCEPTED, reloaded.uiState.value.activeNegotiation!!.status)

        val cashBeforeBuy = reloaded.uiState.value.save.cash
        val expectedCosts = DealCostEngine.calculateBuyCosts(
            offerPrice = discountedCounter,
            car = inspectedListing.car,
            season = reloaded.uiState.value.save.season,
            activeEvent = reloaded.uiState.value.save.activeEvent,
            hasTowTruck = false
        )
        reloaded.confirmBuyDeal()

        val boughtCar = reloaded.uiState.value.save.inventory.first { it.uid == targetListing.car.uid }
        assertEquals("Negotiated price must become exact purchasePrice", discountedCounter, boughtCar.purchasePrice)
        assertEquals("Total load (price+notary+tax+tow) must be deducted", cashBeforeBuy - expectedCosts.totalLoad, reloaded.uiState.value.save.cash)
    }

    @Test
    fun ownedInspectionAndCertificateModUseConsistentFullInspectionLogic() {
        val listing = flawedListing()
        val viaDirect = DealActions.applyFullInspection(listing.car, feePaid = 8_000L)
        val viaWorkshop = DealActions.applyModMutation(listing.car, CarModType.EKSPERTIZ_SERTIFIKA, costPaid = 8_000L, nowMs = 1_000L)

        assertEquals(viaDirect.inspected, viaWorkshop.inspected)
        assertEquals(viaDirect.revealedStories, viaWorkshop.revealedStories)
        assertEquals(viaDirect.revealedFlaws, viaWorkshop.revealedFlaws)
        assertEquals(viaDirect.disclosedParts, viaWorkshop.disclosedParts)
        assertEquals(viaDirect.disclosedKm, viaWorkshop.disclosedKm)
        assertEquals(viaDirect.disclosedTramer, viaWorkshop.disclosedTramer)
        assertEquals(viaDirect.expensesSpent, viaWorkshop.expensesSpent)
        assertTrue(viaWorkshop.hasCertificate)
    }
}
