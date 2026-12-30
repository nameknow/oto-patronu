package com.otopatronu

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.BuyerOffer
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PartCondition
import com.otopatronu.data.PartZone
import com.otopatronu.data.Season
import com.otopatronu.data.SellerArchetype
import com.otopatronu.engine.CarGenerator
import com.otopatronu.engine.NegotiationEngine
import com.otopatronu.engine.NegotiationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class NegotiationEngineTest {

    @Test
    fun presentingFlawReducesPriceOnce() {
        val spec = CarCatalog.allSpecs.first()
        val rawCar = CarGenerator.generateCar(
            spec = spec,
            channel = AcquisitionChannel.OTO_PAZARI,
            day = 1,
            season = Season.ILKBAHAR,
            activeEvent = null,
            idProvider = { "car_1" },
            rng = Random(7)
        ).copy(
            hiddenFlaws = listOf(HiddenFlawType.SASE_ISLEMLI),
            actualParts = PartZone.entries.associateWith {
                if (it == PartZone.SASE) PartCondition.ISLEMLI else PartCondition.ORIJINAL
            },
            inspected = true
        )
        val listing = MarketListing(
            id = "lst_1",
            car = rawCar,
            askingPrice = 400_000L,
            sellerName = "Test Satıcı",
            archetype = SellerArchetype.ACILCI,
            expiresOnDay = 2,
            note = "Test"
        )
        val session = NegotiationEngine.startBuySession(listing, reputation = 4.0)
        assertTrue(session.availableFlaws.isNotEmpty())
        val flawKey = session.availableFlaws.first().key

        val afterFirst = NegotiationEngine.presentFlaw(session, flawKey)
        assertTrue("Flaw must lower counter price", afterFirst.currentCounter < session.currentCounter)

        val afterDuplicate = NegotiationEngine.presentFlaw(afterFirst, flawKey)
        assertEquals("Same flaw cannot be reused", afterFirst.currentCounter, afterDuplicate.currentCounter)
    }

    @Test
    fun extremeLowballCausesWalkAway() {
        val spec = CarCatalog.allSpecs.first()
        val car = CarGenerator.generateCar(spec, AcquisitionChannel.OTO_PAZARI, 1, Season.ILKBAHAR, null, { "c1" }, Random(11))
        val listing = MarketListing("l1", car, 500_000L, "Usta", SellerArchetype.USTA_ALSATCI, 2, "Net")

        var session = NegotiationEngine.startBuySession(listing, reputation = 3.5)
        repeat(4) {
            session = NegotiationEngine.submitOffer(session, 150_000L)
        }
        assertEquals(NegotiationStatus.WALKED_AWAY, session.status)
        assertEquals(0, session.patience)
    }

    @Test
    fun sellStrengthArgumentRaisesBuyerOffer() {
        val spec = CarCatalog.allSpecs.first()
        val car = CarGenerator.generateCar(spec, AcquisitionChannel.OTO_PAZARI, 1, Season.ILKBAHAR, null, { "c2" }, Random(3))
            .copy(
                hasCertificate = true,
                cleaningLevel = 98,
                mechanicalLevel = 95,
                actualParts = PartZone.entries.associateWith { PartCondition.ORIJINAL }
            )
        val offer = BuyerOffer("o1", car.uid, "Alıcı", SellerArchetype.TITIZ_MEMUR, 450_000L, 2)
        val session = NegotiationEngine.startSellSession(car, offer, reputation = 4.2, hideFlaws = false)
        assertTrue(session.availableStrengths.isNotEmpty())
        val boosted = NegotiationEngine.presentStrength(session, session.availableStrengths.first().key)
        assertTrue(boosted.currentCounter > session.currentCounter)
    }
}
