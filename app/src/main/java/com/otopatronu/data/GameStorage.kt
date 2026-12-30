package com.otopatronu.data

import kotlinx.serialization.Serializable

@Serializable
data class StoredProgress(
    val ownedEquipment: List<String> = emptyList(),
    val unlockedSkills: List<String> = emptyList(),
    val favorites: List<String> = emptyList()
) {
    fun isEmpty(): Boolean =
        ownedEquipment.isEmpty() && unlockedSkills.isEmpty() && favorites.isEmpty()
}

data class SnapshotRestoreResult(
    val save: GameSaveState,
    val salesHistory: List<SoldCarRecord>,
    val progress: StoredProgress?
)

interface GameStorage {
    fun loadState(): GameSaveState?
    fun loadSalesHistory(): List<SoldCarRecord>
    fun loadProgress(): StoredProgress?
    fun saveProgress(progress: StoredProgress)
    fun saveStateTransaction(
        state: GameSaveState,
        saveDaySnapshot: Boolean,
        newSale: SoldCarRecord? = null,
        progress: StoredProgress? = null
    )
    fun replaceSalesHistory(records: List<SoldCarRecord>)
    fun listSnapshotDays(): List<Int>
    fun restoreSnapshot(day: Int): SnapshotRestoreResult?
    fun resetAll()
}

interface ProgressStorage {
    fun loadProgress(): StoredProgress
    fun saveProgress(progress: StoredProgress)
    fun clearAll()
}
