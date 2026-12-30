package com.otopatronu

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.Season
import com.otopatronu.data.SellerArchetype
import com.otopatronu.data.VehicleSegment
import com.otopatronu.engine.CarGenerator
import com.otopatronu.engine.NegotiationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DialogueAndV2Test {

    @Test
    fun expandedCatalogHas72ModelsAnd16BrandsWithDeterministicPlates() {
        assertEquals(16, CarCatalog.allowedBrands.size)
        assertTrue("Expected at least 72 models", CarCatalog.allSpecs.size >= 72)
        VehicleSegment.entries.forEach { seg ->
            assertTrue("Segment $seg should have 12 models", CarCatalog.bySegment(seg).size >= 12)
        }
        val plate1 = CarCatalog.plateForUid("car_demo_1")
        val plate2 = CarCatalog.plateForUid("car_demo_1")
        assertEquals(plate1, plate2)
        assertTrue(CarCatalog.cityForUid("car_demo_1").contains(","))
    }

    @Test
    fun askingSellerQuestionOnInspectedFlawCatchesLieAndDropsPrice() {
        val spec = CarCatalog.allSpecs.first()
        val car = CarGenerator.generateCar(
            spec = spec,
            channel = AcquisitionChannel.OTO_PAZARI,
            day = 1,
            season = Season.ILKBAHAR,
            activeEvent = null,
            idProvider = { "lie_car" },
            rng = Random(5)
        ).copy(
            inspected = true,
            hiddenFlaws = listOf(HiddenFlawType.KM_DUSURULMUS),
            actualParts = PartZone.entries.associateWith { PartCondition.ORIJINAL }
        )
        val listing = MarketListing(
            id = "lst_lie",
            car = car,
            askingPrice = 420_000L,
            sellerName = "Niyazi Usta",
            archetype = SellerArchetype.USTA_ALSATCI,
            expiresOnDay = 2,
            note = "Km kesin orijinal"
        )
        val session = NegotiationEngine.startBuySession(listing, reputation = 4.0)
        val afterQuestion = NegotiationEngine.askQuestion(session, "km")

        assertEquals(1, afterQuestion.caughtLieCount)
        assertTrue("Catching lie must lower counter price", afterQuestion.currentCounter < session.currentCounter)
    }

    @Test
    fun bluffWorksOnUrgentSellerAndIsSingleUse() {
        val spec = CarCatalog.allSpecs.first()
        val car = CarGenerator.generateCar(spec, AcquisitionChannel.ACIL_NAKIT, 1, Season.YAZ, null, { "bluff_1" }, Random(9))
        val listing = MarketListing("lst_b", car, 380_000L, "Acil Satıcı", SellerArchetype.ACILCI, 1, "Acil")
        val session = NegotiationEngine.startBuySession(listing, reputation = 3.8)
        val afterBluff = NegotiationEngine.attemptBluff(session)

        assertTrue(afterBluff.bluffUsed)
        assertTrue("Bluff on ACILCI should lower price", afterBluff.currentCounter < session.currentCounter)
        val secondBluff = NegotiationEngine.attemptBluff(afterBluff)
        assertEquals(afterBluff.currentCounter, secondBluff.currentCounter)
    }
}
