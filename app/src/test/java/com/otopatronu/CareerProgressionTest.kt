package com.otopatronu

import com.otopatronu.data.CareerTier
import com.otopatronu.data.CrisisOption
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.StaffState
import com.otopatronu.engine.CareerProgression
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CareerProgressionTest {

    @Test
    fun tiersScaleCapacityAndUpgradeGatingWorks() {
        assertEquals(5, CareerTier.entries.size)
        assertEquals(2, CareerTier.SOKAK_ALSATCISI.capacity)
        assertEquals(4, CareerTier.MAHALLE_GALERISI.capacity)
        assertEquals(8, CareerTier.OTO_CENTER_SHOWROOM.capacity)
        assertEquals(15, CareerTier.LUKS_ITHALAT_FILOSU.capacity)
        assertEquals(Int.MAX_VALUE, CareerTier.OTOMOTIV_IMPARATORLUGU.capacity)
        assertNull(CareerProgression.nextTier(CareerTier.OTOMOTIV_IMPARATORLUGU))

        val starter = GameSaveState(cash = 100_000L, reputation = 3.5, totalSalesCount = 1)
        assertFalse(CareerProgression.canUpgrade(starter))

        val eligible = GameSaveState(cash = 250_000L, reputation = 3.8, totalSalesCount = 4)
        assertTrue(CareerProgression.canUpgrade(eligible))
    }

    @Test
    fun taxIsNonNegativeAndEmpireGeneratesPassiveIncome() {
        assertEquals(0L, CareerProgression.calculateWeeklyTax(-50_000L))
        assertEquals(0L, CareerProgression.calculateWeeklyTax(0L))
        assertEquals(12_000L, CareerProgression.calculateWeeklyTax(100_000L))

        val empire = GameSaveState(
            tier = CareerTier.OTOMOTIV_IMPARATORLUGU,
            staff = StaffState(branches = 2, fleetUnits = 3)
        )
        assertTrue(CareerProgression.dailyPassiveIncome(empire) > 0L)
    }

    @Test
    fun crisisRescueRestoresSolvency() {
        val broke = GameSaveState(cash = -120_000L, crisisActive = true)
        val restructured = CareerProgression.applyCrisisRescue(
            broke,
            CrisisOption.YUKSEK_FAIZLI_YAPILANDIRMA,
            Random(5)
        )
        assertFalse(restructured.crisisActive)
        assertTrue(restructured.cash > 0L)
        assertTrue(restructured.loans.isNotEmpty())

        val consigned = CareerProgression.applyCrisisRescue(
            broke,
            CrisisOption.KONSINYE_KOMISYON_ISI,
            Random(9)
        )
        assertFalse(consigned.crisisActive)
        assertTrue(consigned.cash >= 0L)
        assertTrue(consigned.inventory.any { it.isConsignment })
    }
}
