package com.otopatronu

import com.otopatronu.data.AppSettings
import com.otopatronu.data.GameSaveState
import com.otopatronu.data.GameStorage
import com.otopatronu.data.JsonSafe
import com.otopatronu.data.ProgressStorage
import com.otopatronu.data.SettingsStorage
import com.otopatronu.data.SnapshotRestoreResult
import com.otopatronu.data.SoldCarRecord
import com.otopatronu.data.StoredProgress
import kotlinx.serialization.builtins.ListSerializer

/**
 * Test double implementing GameStorage with real JsonSafe JSON serialization so
 * unit/integration tests exercise real serialization, snapshot fallback, rollback,
 * and restart semantics without requiring an Android device.
 */
internal class InMemoryGameStorage : GameStorage {
    var primaryStateJson: String? = null
    private val snapshots = linkedMapOf<Int, Triple<String, String?, String?>>()
    private val sales = mutableListOf<SoldCarRecord>()
    private var progressJson: String? = null
    var failNextWrite: Boolean = false

    override fun loadState(): GameSaveState? {
        if (JsonSafe.validateGameStateJson(primaryStateJson)) {
            JsonSafe.decodeOrNull(GameSaveState.serializer(), primaryStateJson)?.let { return it }
        }
        snapshots.keys.sortedDescending().forEach { day ->
            val raw = snapshots[day]?.first
            if (JsonSafe.validateGameStateJson(raw)) {
                JsonSafe.decodeOrNull(GameSaveState.serializer(), raw)?.let { return it }
            }
        }
        return null
    }

    override fun loadSalesHistory(): List<SoldCarRecord> = sales.toList()

    override fun loadProgress(): StoredProgress? =
        JsonSafe.decodeOrNull(StoredProgress.serializer(), progressJson)

    override fun saveProgress(progress: StoredProgress) {
        if (failNextWrite) {
            failNextWrite = false
            throw IllegalStateException("Simulated progress write failure")
        }
        progressJson = JsonSafe.encode(StoredProgress.serializer(), progress)
    }

    override fun saveStateTransaction(
        state: GameSaveState,
        saveDaySnapshot: Boolean,
        newSale: SoldCarRecord?,
        progress: StoredProgress?
    ) {
        if (failNextWrite) {
            failNextWrite = false
            throw IllegalStateException("Simulated SQLite transaction failure")
        }
        val payload = JsonSafe.encode(GameSaveState.serializer(), state)
        val pJson = progress?.let { JsonSafe.encode(StoredProgress.serializer(), it) }
        primaryStateJson = payload
        if (newSale != null) {
            sales.removeAll { it.id == newSale.id }
            sales.add(0, newSale)
        }
        if (pJson != null) {
            progressJson = pJson
        }
        if (saveDaySnapshot) {
            val salesJson = JsonSafe.encode(ListSerializer(SoldCarRecord.serializer()), sales.toList())
            snapshots[state.day] = Triple(payload, salesJson, pJson ?: progressJson)
            while (snapshots.size > 5) {
                val oldest = snapshots.keys.minOrNull() ?: break
                snapshots.remove(oldest)
            }
        }
    }

    override fun replaceSalesHistory(records: List<SoldCarRecord>) {
        sales.clear()
        sales.addAll(records)
    }

    override fun listSnapshotDays(): List<Int> = snapshots.keys.sortedDescending().take(5)

    override fun restoreSnapshot(day: Int): SnapshotRestoreResult? {
        val snap = snapshots[day] ?: return null
        if (!JsonSafe.validateGameStateJson(snap.first)) return null
        val restoredSave = JsonSafe.decodeOrNull(GameSaveState.serializer(), snap.first) ?: return null
        val restoredSales = snap.second?.let {
            JsonSafe.decodeOrNull(ListSerializer(SoldCarRecord.serializer()), it)
        }
        val restoredProgress = snap.third?.let {
            JsonSafe.decodeOrNull(StoredProgress.serializer(), it)
        }
        primaryStateJson = JsonSafe.encode(GameSaveState.serializer(), restoredSave)
        if (restoredSales != null) {
            sales.clear()
            sales.addAll(restoredSales)
        }
        if (restoredProgress != null) {
            progressJson = JsonSafe.encode(StoredProgress.serializer(), restoredProgress)
        }
        return SnapshotRestoreResult(restoredSave, sales.toList(), restoredProgress)
    }

    override fun resetAll() {
        primaryStateJson = null
        snapshots.clear()
        sales.clear()
        progressJson = null
    }
}

internal class InMemoryProgressStorage(
    private var stored: StoredProgress = StoredProgress()
) : ProgressStorage {
    override fun loadProgress(): StoredProgress = stored
    override fun saveProgress(progress: StoredProgress) { stored = progress }
    override fun clearAll() { stored = StoredProgress() }
}

internal class InMemorySettingsStorage(
    private var settings: AppSettings = AppSettings()
) : SettingsStorage {
    override fun load(): AppSettings = settings
    override fun save(settings: AppSettings) { this.settings = settings }
}
