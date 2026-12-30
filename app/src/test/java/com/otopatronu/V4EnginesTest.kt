package com.otopatronu

import com.otopatronu.data.*
import com.otopatronu.engine.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class V4EnginesTest {

    private fun sampleCar(
        uid: String = "car_1",
        specId: String = CarCatalog.allSpecs.first().id,
        hiddenFlaws: List<HiddenFlawType> = emptyList(),
        storyTags: List<CarStoryTag> = listOf(CarStoryTag.ILK_SAHIBINDEN),
        listingPrice: Long = 0L,
        cleaning: Int = 85,
        mechanical: Int = 85
    ): CarInstance {
        val cleanParts = PartZone.entries.associateWith { PartCondition.ORIJINAL }
        return CarInstance(
            uid = uid,
            specId = specId,
            brand = "Anadolu",
            model = "Fiorin",
            segment = VehicleSegment.EKONOMI,
            year = 2021,
            fuel = FuelType.BENZIN,
            transmission = TransmissionType.MANUEL,
            engineDesc = "1.4 Benzin",
            colorHex = 0xFFE5E7EBL,
            colorName = "Beyaz",
            disclosedKm = 68_000,
            actualKm = if (HiddenFlawType.KM_DUSURULMUS in hiddenFlaws) 168_000 else 68_000,
            disclosedTramer = 0L,
            actualTramer = if (HiddenFlawType.YUKSEK_TRAMER in hiddenFlaws) 65_000L else 0L,
            disclosedParts = cleanParts,
            actualParts = cleanParts,
            hiddenFlaws = hiddenFlaws,
            purchasePrice = 300_000L,
            listingPrice = listingPrice,
            isListedForSale = true,
            cleaningLevel = cleaning,
            mechanicalLevel = mechanical,
            storyTags = storyTags
        )
    }

    @Test
    fun organicBuyerProbabilityReflectsPriceConditionAndStory() {
        val base = sampleCar(storyTags = listOf(CarStoryTag.ILK_SAHIBINDEN, CarStoryTag.SERVIS_DEFTERI_DOLU))
        val fair = EconomyEngine.calculateFairMarketValue(base, Season.YAZ, null)
        val cheapGood = base.copy(listingPrice = (fair * 0.88).toLong(), cleaningLevel = 95, mechanicalLevel = 95)
        val overpricedBad = base.copy(
            listingPrice = (fair * 1.24).toLong(),
            cleaningLevel = 30,
            mechanicalLevel = 40,
            storyTags = listOf(CarStoryTag.TAKSIDEN_CIKMA)
        )

        val pGood = LiveMarketEngine.calculateOfferProbability(cheapGood, Season.YAZ, 4.5, 1, null)
        val pBad = LiveMarketEngine.calculateOfferProbability(overpricedBad, Season.YAZ, 3.0, 0, null)

        assertTrue("Well-priced clean car should attract much higher buyer probability", pGood > pBad + 0.12)
        assertTrue(pGood in 0.02..0.42)
        assertTrue(pBad in 0.02..0.42)
    }

    @Test
    fun sellerLieTriggersProInspectionRefundAndNegotiationEvidence() {
        val tamperedCar = sampleCar(hiddenFlaws = listOf(HiddenFlawType.KM_DUSURULMUS))
        val claims = ClaimEngine.buildInitialClaims(tamperedCar, PersonaType.GALERI_KURDU, Random(42))
        val listing = MarketListing(
            id = "lst_1",
            car = tamperedCar,
            askingPrice = 420_000L,
            sellerName = "Murat Usta",
            archetype = SellerArchetype.USTA_ALSATCI,
            expiresOnDay = 2,
            note = "Temiz",
            persona = PersonaType.GALERI_KURDU,
            claims = claims
        )

        val proRes = InspectionEngine.runProInspection(listing, ProInspectionPackage.TAM, null)

        assertTrue("Seller must pay pro inspection when caught lying on KM", proRes.sellerPaidByLieRule)
        assertEquals(0L, proRes.playerPaidFee)
        assertTrue(proRes.caughtLieCount >= 1)
        assertTrue(proRes.updatedListing.claims.any { it.topic == ClaimTopic.KM && it.status == ClaimStatus.LIE })

        val neg = NegotiationEngine.startBuySession(proRes.updatedListing, 4.0)
        assertTrue(neg.evidenceCount >= 1)
        val afterEvidence = NegotiationEngine.presentEvidence(neg)
        assertTrue("Presenting lie evidence must drop asking counter", afterEvidence.currentCounter < neg.currentCounter)
        assertTrue(afterEvidence.evidenceUsed)
    }

    @Test
    fun tradeInTransfersIncomingCarAndCashDifferenceCorrectly() {
        val rng = Random(123)
        val expensiveSpec = CarCatalog.allSpecs.maxBy { it.basePrice }
        val targetCar = sampleCar(uid = "sell_1", specId = expensiveSpec.id).copy(
            brand = expensiveSpec.brand,
            model = expensiveSpec.model,
            segment = expensiveSpec.segment,
            purchasePrice = 900_000L,
            expensesSpent = 20_000L,
            listingPrice = 1_150_000L
        )
        val offer = TradeInEngine.buildTradeInOffer(targetCar, 5, Season.ILKBAHAR, null, { "tr_${rng.nextInt(9999)}" }, rng)
        assertNotNull("Trade-in offer should be generated for high-value car", offer)
        assertNotNull(offer!!.tradeInCar)
        assertTrue(offer.cashTopUp > 0L)
        assertEquals(offer.tradeInValue + offer.cashTopUp, offer.offerPrice)

        val state = GameSaveState(
            initialized = true,
            cash = 200_000L,
            day = 5,
            tier = CareerTier.MAHALLE_GALERISI,
            inventory = listOf(targetCar),
            buyerOffers = listOf(offer)
        )
        val executed = TradeInEngine.executeTradeIn(state, targetCar, offer)
        assertNotNull(executed)
        val res = executed!!
        assertEquals(200_000L + offer.cashTopUp, res.nextState.cash)
        assertEquals(1, res.nextState.inventory.size)
        assertEquals(offer.tradeInCar!!.uid, res.nextState.inventory.first().uid)
        assertTrue(res.saleRecord.wasTradeIn)
        assertEquals(offer.offerPrice - 920_000L, res.saleRecord.netProfit)
    }

    @Test
    fun salesLedgerSummarizesBestWorstAndSegmentsAccurately() {
        val records = listOf(
            SoldCarRecord("s1", 2, "Anadolu", "Fiorin", 2019, VehicleSegment.EKONOMI, 250_000L, 10_000L, 310_000L, 50_000L, "Ali"),
            SoldCarRecord("s2", 3, "Bavaria", "M340", 2021, VehicleSegment.SPOR_LUKS, 1_200_000L, 40_000L, 1_420_000L, 180_000L, "Veli"),
            SoldCarRecord("s3", 4, "Anadolu", "Klio", 2018, VehicleSegment.EKONOMI, 300_000L, 25_000L, 295_000L, -30_000L, "Can")
        )
        val summary = SalesLedger.summarize(records)
        assertEquals(3, summary.totalCount)
        assertEquals(200_000L, summary.totalNetProfit)
        assertEquals("s2", summary.bestDeal?.id)
        assertEquals("s3", summary.worstDeal?.id)

        val ekoStat = summary.bySegment.first { it.segment == VehicleSegment.EKONOMI }
        assertEquals(2, ekoStat.count)
        assertEquals(20_000L, ekoStat.totalProfit)
        assertEquals(10_000L, ekoStat.averageProfit)
    }

    @Test
    fun contentVarietyAndBackupCodecMeetV4Targets() {
        assertTrue("Need >= 60 title templates", ListingTextBank.totalTitleVariations() >= 60)
        assertTrue("Need >= 12 archetypes", PersonaType.entries.size >= 12)

        val save = GameDayProcessor.createInitialState("Kaan", "Test Galeri", Random(7))
        val encoded = BackupCodec.encode(save, emptyList(), setOf("boya_olcer"), setOf("usta_kulagi"), setOf("fav1"))
        val decoded = BackupCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(save.galleryName, decoded!!.save.galleryName)
        assertEquals(listOf("boya_olcer"), decoded.ownedEquipment)
        assertFalse(decoded.save.listings.isEmpty())
        assertTrue(decoded.save.listings.all { it.title.isNotBlank() && it.car.storyTags.isNotEmpty() })
    }
}
