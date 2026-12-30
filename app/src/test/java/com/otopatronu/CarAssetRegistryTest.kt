package com.otopatronu

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.CarAssetRegistry
import com.otopatronu.data.CarCatalog
import com.otopatronu.data.Season
import com.otopatronu.data.VehicleBodyStyle
import com.otopatronu.data.VehicleSegment
import com.otopatronu.engine.CarGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class CarAssetRegistryTest {

    private fun resolveAssetsImgDir(): File {
        val candidates = listOf(
            File("src/main/assets/img"),
            File("app/src/main/assets/img")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate assets/img directory from cwd=${File(".").absolutePath}")
    }

    @Test
    fun all72CatalogSpecsHaveExplicitValidBodyStyle() {
        assertEquals("Catalog must have 72 vehicle specs", 72, CarCatalog.allSpecs.size)
        val validStyles = VehicleBodyStyle.entries.toSet()
        CarCatalog.allSpecs.forEach { spec ->
            assertTrue("Spec ${spec.id} must have valid bodyStyle", spec.bodyStyle in validStyles)
            assertTrue("Primary asset key must not be blank for ${spec.id}", CarAssetRegistry.carAssetKey(spec).isNotBlank())
            assertTrue("Fallback asset key must not be blank for ${spec.id}", CarAssetRegistry.carFallbackAssetKey(spec).isNotBlank())
        }
    }

    @Test
    fun panelvanModelsNeverResolveToPickupAsset() {
        val panelvanKeywords = listOf("Fiorin", "Doblo", "Konekt", "Caddo", "Partnera", "Kargo", "Kervan", "Nakil", "Lojistik", "Ekspres", "Kurye")
        val commercialSpecs = CarCatalog.bySegment(VehicleSegment.HAFIF_TICARI)
        assertEquals(12, commercialSpecs.size)

        val rng = Random(7)
        var counter = 1
        commercialSpecs.forEach { spec ->
            val car = CarGenerator.generateCar(
                spec = spec,
                channel = AcquisitionChannel.OTO_PAZARI,
                day = 1,
                season = Season.ILKBAHAR,
                activeEvent = null,
                idProvider = { "tic_test_${counter++}" },
                rng = rng
            )
            val resolvedKey = CarAssetRegistry.carAssetKey(car)
            val fallbackKey = CarAssetRegistry.carFallbackAssetKey(car)
            assertEquals("Instance key must match spec key for ${spec.id}", CarAssetRegistry.carAssetKey(spec), resolvedKey)

            val isPanelvan = panelvanKeywords.any { kw -> spec.model.contains(kw, ignoreCase = true) }
            if (isPanelvan) {
                assertNotEquals("Panelvan ${spec.id} (${spec.model}) must never map to pickup", "car_ticari_pikap", resolvedKey)
                assertNotEquals("Panelvan ${spec.id} (${spec.model}) fallback must never map to pickup", "car_ticari_pikap", fallbackKey)
                assertTrue(
                    "Panelvan ${spec.id} must be PANELVAN or PANELVAN_KOMPAKT",
                    spec.bodyStyle == VehicleBodyStyle.PANELVAN || spec.bodyStyle == VehicleBodyStyle.PANELVAN_KOMPAKT
                )
            } else {
                assertEquals("True pickup ${spec.id} (${spec.model}) must map to PIKAP", VehicleBodyStyle.PIKAP, spec.bodyStyle)
                assertEquals("True pickup ${spec.id} (${spec.model}) must use pickup photo", "car_ticari_pikap", resolvedKey)
            }
        }
    }

    @Test
    fun allResolvedPrimaryFallbackStageAndMentorAssetsExistOnDisk() {
        val imgDir = resolveAssetsImgDir()

        CarCatalog.allSpecs.forEach { spec ->
            val primaryKey = CarAssetRegistry.carAssetKey(spec)
            val fallbackKey = CarAssetRegistry.carFallbackAssetKey(spec)
            val primaryFile = File(imgDir, "$primaryKey.webp.b64")
            val fallbackFile = File(imgDir, "$fallbackKey.webp.b64")

            assertTrue("Missing primary asset ${primaryFile.path} for ${spec.id} (${spec.brand} ${spec.model})", primaryFile.isFile && primaryFile.length() > 100L)
            assertTrue("Missing fallback asset ${fallbackFile.path} for ${spec.id} (${spec.brand} ${spec.model})", fallbackFile.isFile && fallbackFile.length() > 100L)
        }

        for (level in 1..5) {
            val stageKey = CarAssetRegistry.stageAssetKey(level)
            val stageFile = File(imgDir, "$stageKey.webp.b64")
            assertTrue("Missing dealership stage asset ${stageFile.path}", stageFile.isFile && stageFile.length() > 100L)
        }

        val mentorFile = File(imgDir, "${CarAssetRegistry.MENTOR_NECMI_ASSET_KEY}.webp.b64")
        assertTrue("Missing mentor avatar asset ${mentorFile.path}", mentorFile.isFile && mentorFile.length() > 100L)
    }
}
