package com.otopatronu.engine

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.CarInstance
import com.otopatronu.data.CarStoryTag
import com.otopatronu.data.HiddenFlawType
import com.otopatronu.data.PartCondition
import com.otopatronu.data.VehicleSegment
import kotlin.random.Random

object CarStoryEngine {
    fun assignStories(car: CarInstance, rng: Random): List<CarStoryTag> {
        val tags = mutableListOf<CarStoryTag>()
        val isClean = car.hiddenFlaws.isEmpty() &&
            car.actualParts.values.count { it != PartCondition.ORIJINAL } <= 1

        if (car.channel == AcquisitionChannel.ICRA_BANKA || car.actualKm > 170_000) {
            if (rng.nextDouble() < 0.45) tags.add(CarStoryTag.FILODAN_CIKMA)
        }
        if (car.segment == VehicleSegment.EKONOMI || car.segment == VehicleSegment.AILE_SEDAN) {
            if (car.actualKm >= 210_000 && rng.nextDouble() < 0.40) {
                tags.add(CarStoryTag.TAKSIDEN_CIKMA)
            }
        }
        if (car.segment == VehicleSegment.SPOR_LUKS || car.segment == VehicleSegment.AILE_SEDAN) {
            if (car.year >= 2019 && isClean && rng.nextDouble() < 0.35) {
                tags.add(CarStoryTag.MAKAMDAN_CIKMA)
            }
        }
        if (car.actualKm < 90_000 && car.year <= 2019 && rng.nextDouble() < 0.38) {
            tags.add(CarStoryTag.UZUN_SURE_YATMIS)
        }
        if (isClean && car.actualKm < 140_000 && rng.nextDouble() < 0.50) {
            tags.add(CarStoryTag.ILK_SAHIBINDEN)
        }
        if (car.mechanicalLevel >= 70 && !car.hiddenFlaws.contains(HiddenFlawType.KM_DUSURULMUS)) {
            if (rng.nextDouble() < 0.45) tags.add(CarStoryTag.SERVIS_DEFTERI_DOLU)
        }
        if (car.mechanicalLevel >= 65 && rng.nextDouble() < 0.42) {
            tags.add(CarStoryTag.AGIR_BAKIMI_YENI)
        }

        val distinct = tags.distinct().toMutableList()
        if (distinct.isEmpty()) {
            val fallback = if (car.hiddenFlaws.isNotEmpty() || car.actualKm > 180_000) {
                listOf(CarStoryTag.FILODAN_CIKMA, CarStoryTag.UZUN_SURE_YATMIS)
            } else {
                listOf(CarStoryTag.SERVIS_DEFTERI_DOLU, CarStoryTag.AGIR_BAKIMI_YENI, CarStoryTag.ILK_SAHIBINDEN)
            }
            distinct.add(fallback[rng.nextInt(fallback.size)])
        }
        return distinct.take(3)
    }

    fun valueMultiplier(tags: List<CarStoryTag>): Double {
        if (tags.isEmpty()) return 1.0
        var mult = 1.0
        tags.forEach { mult *= it.valueMultiplier }
        return mult.coerceIn(0.76, 1.18)
    }

    fun demandBonus(tags: List<CarStoryTag>): Double {
        if (tags.isEmpty()) return 0.0
        return tags.sumOf { it.demandBonus }.coerceIn(-0.22, 0.24)
    }
}
