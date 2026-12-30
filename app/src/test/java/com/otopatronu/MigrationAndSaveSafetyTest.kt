package com.otopatronu

import com.otopatronu.data.*
import com.otopatronu.engine.*
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MigrationAndSaveSafetyTest {

    @Test
    fun legacyDbV2JsonPayloadWithoutRevealedFlawsDeserializesWithoutDataLoss() {
        // Legacy DB_VERSION=2 JSON payload missing newly added `revealedFlaws` field
        val legacyV2Json = """
            {
              "initialized": true,
              "playerName": "Eski Oyuncu",
              "galleryName": "Klasik Oto Galeri",
              "cash": 512000,
              "reputation": 4.2,
              "day": 9,
              "season": "ILKBAHAR",
              "tier": "MAHALLE_GALERISI",
              "totalSalesCount": 4,
              "totalProfit": 162000,
              "inventory": [
                {
                  "uid": "legacy_car_1",
                  "specId": "eko_anadolu_klio",
                  "brand": "Anadolu",
                  "model": "Klio",
                  "segment": "EKONOMI",
                  "year": 2019,
                  "fuel": "BENZIN",
                  "transmission": "MANUEL",
                  "engineDesc": "1.2 Benzin",
                  "colorHex": 4293256683,
                  "colorName": "Beyaz",
                  "disclosedKm": 84000,
                  "actualKm": 164000,
                  "disclosedTramer": 0,
                  "actualTramer": 45000,
                  "disclosedParts": {"KAPUT":"ORIJINAL","TAVAN":"ORIJINAL","SAG_YAN":"ORIJINAL","SOL_YAN":"ORIJINAL","BAGAJ":"ORIJINAL","SASE":"ORIJINAL","MOTOR":"ORIJINAL","SANZIMAN":"ORIJINAL"},
                  "actualParts": {"KAPUT":"ORIJINAL","TAVAN":"ORIJINAL","SAG_YAN":"ORIJINAL","SOL_YAN":"ORIJINAL","BAGAJ":"ORIJINAL","SASE":"ORIJINAL","MOTOR":"ORIJINAL","SANZIMAN":"ORIJINAL"},
                  "hiddenFlaws": ["KM_DUSURULMUS"],
                  "inspected": true,
                  "purchasePrice": 280000
                }
              ]
            }
        """.trimIndent()

        val storage = InMemoryGameStorage().apply { primaryStateJson = legacyV2Json }
        val legacyProgress = InMemoryProgressStorage(
            StoredProgress(ownedEquipment = listOf("boya_olcer"), unlockedSkills = listOf("usta_kulagi"), favorites = listOf("fav_1"))
        )
        val holder = GameStateHolder(
            storage = storage,
            progressStorage = legacyProgress,
            settingsStorage = InMemorySettingsStorage(),
            ioDispatcher = Dispatchers.Unconfined,
            mainDispatcher = Dispatchers.Unconfined,
            rng = Random(12)
        )

        val ui = holder.uiState.value
        assertTrue(ui.save.initialized)
        assertEquals("Eski Oyuncu", ui.save.playerName)
        assertEquals("Klasik Oto Galeri", ui.save.galleryName)
        assertEquals(512_000L, ui.save.cash)
        assertEquals(9, ui.save.day)
        assertEquals(CareerTier.MAHALLE_GALERISI, ui.save.tier)
        assertEquals(1, ui.save.inventory.size)
        val car = ui.save.inventory.first()
        assertEquals(emptyList<HiddenFlawType>(), car.revealedFlaws)
        // Legacy inspected car still exposes its flaws via effectiveRevealedFlaws
        assertEquals(listOf(HiddenFlawType.KM_DUSURULMUS), InspectionEngine.effectiveRevealedFlaws(car))
        // Legacy V3ProgressStore items migrated automatically into central state & DB
        assertTrue("boya_olcer" in ui.ownedEquipment)
        assertTrue("usta_kulagi" in ui.unlockedSkills)
        assertTrue("fav_1" in ui.favorites)
    }

    @Test
    fun snapshotRestoreRecoversSaveSalesHistoryAndProgressConsistently() {
        val storage = InMemoryGameStorage()
        val holder = GameStateHolder(
            storage = storage,
            progressStorage = InMemoryProgressStorage(),
            settingsStorage = InMemorySettingsStorage(),
            ioDispatcher = Dispatchers.Unconfined,
            mainDispatcher = Dispatchers.Unconfined,
            rng = Random(25)
        )
        holder.startNewCareer("Kaan", "Aslan Galeri")

        // Day 1: buy equipment & end day to snapshot Day 2
        val boyaOlcer = ProgressionCatalog.equipmentList.first { it.id == "boya_olcer" }
        holder.buyEquipment(boyaOlcer)
        assertTrue("boya_olcer" in holder.uiState.value.ownedEquipment)

        holder.endDay() // Snapshot Day 2 created with boya_olcer owned
        val day2Cash = holder.uiState.value.save.cash
        assertEquals(2, holder.uiState.value.save.day)

        // Day 2: advance again to Day 3 and unlock a skill
        holder.unlockSkill("usta_kulagi")
        holder.endDay() // Day 3
        assertEquals(3, holder.uiState.value.save.day)
        assertTrue("usta_kulagi" in holder.uiState.value.unlockedSkills)

        // Restore Day 2 snapshot -> cash, day, and progress must match Day 2 exactly
        holder.restoreSnapshot(2)
        assertEquals(2, holder.uiState.value.save.day)
        assertEquals(day2Cash, holder.uiState.value.save.cash)
        assertTrue("boya_olcer" in holder.uiState.value.ownedEquipment)
        assertFalse("Day 3 skill must not exist in Day 2 snapshot", "usta_kulagi" in holder.uiState.value.unlockedSkills)
    }

    @Test
    fun corruptedPrimaryStateFallsBackToLatestValidDaySnapshot() {
        val storage = InMemoryGameStorage()
        val holder = GameStateHolder(
            storage = storage,
            progressStorage = InMemoryProgressStorage(),
            settingsStorage = InMemorySettingsStorage(),
            ioDispatcher = Dispatchers.Unconfined,
            mainDispatcher = Dispatchers.Unconfined,
            rng = Random(31)
        )
        holder.startNewCareer("Kaan", "Kuzey Oto")
        holder.endDay() // Day 2 snapshot persisted
        val safeCash = holder.uiState.value.save.cash

        // Corrupt primary game_state row to simulate mid-write crash
        storage.primaryStateJson = "{corrupted_json_truncated"

        // Re-opening app must recover from latest valid snapshot with zero data loss
        val recovered = GameStateHolder(
            storage = storage,
            progressStorage = InMemoryProgressStorage(),
            settingsStorage = InMemorySettingsStorage(),
            ioDispatcher = Dispatchers.Unconfined,
            mainDispatcher = Dispatchers.Unconfined,
            rng = Random(31)
        )
        assertTrue(recovered.uiState.value.save.initialized)
        assertEquals(2, recovered.uiState.value.save.day)
        assertEquals("Kuzey Oto", recovered.uiState.value.save.galleryName)
        assertEquals(safeCash, recovered.uiState.value.save.cash)
    }

    @Test
    fun backupExportAndImportRestoresFullCareerSalesAndProgress() {
        val storageA = InMemoryGameStorage()
        val holderA = GameStateHolder(
            storage = storageA,
            progressStorage = InMemoryProgressStorage(),
            settingsStorage = InMemorySettingsStorage(),
            ioDispatcher = Dispatchers.Unconfined,
            mainDispatcher = Dispatchers.Unconfined,
            rng = Random(44)
        )
        holderA.startNewCareer("Kaan", "Ege Oto")
        val listingId = holderA.uiState.value.save.listings.first().id
        holderA.toggleFavorite(listingId)
        holderA.buyEquipment(ProgressionCatalog.equipmentList.first { it.id == "boya_olcer" })
        val backupJson = holderA.exportBackupJson()

        // Import into a brand-new storage/holder
        val storageB = InMemoryGameStorage()
        val holderB = GameStateHolder(
            storage = storageB,
            progressStorage = InMemoryProgressStorage(),
            settingsStorage = InMemorySettingsStorage(),
            ioDispatcher = Dispatchers.Unconfined,
            mainDispatcher = Dispatchers.Unconfined,
            rng = Random(99)
        )
        var callbackFired = false
        holderB.importBackupJson(backupJson) { callbackFired = true }

        assertTrue(callbackFired)
        assertEquals("Ege Oto", holderB.uiState.value.save.galleryName)
        assertTrue("boya_olcer" in holderB.uiState.value.ownedEquipment)
        assertTrue(listingId in holderB.uiState.value.favorites)
        assertNotNull(storageB.loadState())
    }
}
