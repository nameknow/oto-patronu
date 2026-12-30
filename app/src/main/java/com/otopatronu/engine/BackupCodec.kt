package com.otopatronu.engine

import com.otopatronu.data.CareerBackup
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.JsonSafe
import com.otopatronu.data.SoldCarRecord

object BackupCodec {
    fun encode(
        save: GameSaveState,
        salesHistory: List<SoldCarRecord>,
        ownedEquipment: Set<String>,
        unlockedSkills: Set<String>,
        favorites: Set<String>,
        nowMs: Long = System.currentTimeMillis()
    ): String {
        val payload = CareerBackup(
            version = 4,
            exportedAtMs = nowMs,
            save = save,
            salesHistory = salesHistory,
            ownedEquipment = ownedEquipment.toList(),
            unlockedSkills = unlockedSkills.toList(),
            favorites = favorites.toList()
        )
        return JsonSafe.encode(CareerBackup.serializer(), payload)
    }

    fun decode(raw: String?): CareerBackup? {
        if (raw.isNullOrBlank()) return null
        val backup = JsonSafe.decodeOrNull(CareerBackup.serializer(), raw) ?: return null
        if (backup.save.day < 1) return null
        return backup
    }
}
