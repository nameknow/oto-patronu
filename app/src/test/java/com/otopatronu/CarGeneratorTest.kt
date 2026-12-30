package com.otopatronu

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.CareerTier
import com.otopatronu.data.PartZone
import com.otopatronu.data.Season
import com.otopatronu.data.VehicleSegment
import com.otopatronu.engine.CarGenerator
import com.otopatronu.engine.EconomyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CarGeneratorTest {

    @Test
    fun catalogMeetsModelBrandAndSegmentContract() {
        assertTrue("Expected at least 42 models", CarCatalog.allSpecs.size >= 42)
        assertEquals(6, VehicleSegment.entries.size)
        VehicleSegment.entries.forEach { seg ->
            assertTrue("Segment $seg must have models", CarCatalog.bySegment(seg).isNotEmpty())
        }
        CarCatalog.allSpecs.forEach { spec ->
            assertTrue("Unauthorized brand ${spec.brand}", spec.brand in CarCatalog.allowedBrands)
            assertTrue("Invalid price for ${spec.id}", spec.basePrice > 0L)
        }
    }

    @Test
    fun generatedCarHasEightZonesAndInspectionRevealsTruth() {
        val rng = Random(42)
        var id = 1
        val spec = CarCatalog.allSpecs.first()
        val car = CarGenerator.generateCar(
            spec = spec,
            channel = AcquisitionChannel.OTO_PAZARI,
            day = 1,
            season = Season.ILKBAHAR,
            activeEvent = null,
            idProvider = { "c_${id++}" },
            rng = rng
        )
        assertEquals(8, PartZone.entries.size)
        assertEquals(8, car.actualParts.size)
        assertEquals(8, car.disclosedParts.size)
        assertFalse(car.inspected)

        val inspected = CarGenerator.inspectCar(car)
        assertTrue(inspected.inspected)
        assertEquals(inspected.actualKm, inspected.disclosedKm)
        assertEquals(inspected.actualTramer, inspected.disclosedTramer)
        assertEquals(inspected.actualParts, inspected.disclosedParts)
    }

    @Test
    fun icraListingsDisableInspectionAndDiscountPrices() {
        val rng = Random(99)
        var id = 1
        val listings = CarGenerator.generateDailyListings(
            tier = CareerTier.MAHALLE_GALERISI,
            day = 2,
            season = Season.YAZ,
            activeEvent = null,
            idProvider = { "l_${id++}" },
            rng = rng
        )
        val bazaar = listings.filter { it.car.channel == AcquisitionChannel.OTO_PAZARI }
        val icra = listings.filter { it.car.channel == AcquisitionChannel.ICRA_BANKA }
        val urgent = listings.filter { it.car.channel == AcquisitionChannel.ACIL_NAKIT }

        assertTrue("Bazaar count must be 6..10", bazaar.size in 6..10)
        assertTrue("Icra listings must exist", icra.isNotEmpty())
        assertTrue("Urgent listings must exist", urgent.isNotEmpty())
        icra.forEach { listing ->
            assertFalse("Icra cars cannot be inspected", listing.car.canInspect)
            val fair = EconomyEngine.calculateFairMarketValue(listing.car, Season.YAZ, null, true)
            assertTrue("Icra price should be discounted", listing.askingPrice < fair)
        }
    }
}
