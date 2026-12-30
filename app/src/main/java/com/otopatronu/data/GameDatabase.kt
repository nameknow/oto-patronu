package com.otopatronu.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.otopatronu.data.DatabaseSchema.DB_NAME
import com.otopatronu.data.DatabaseSchema.DB_VERSION
import com.otopatronu.data.DatabaseSchema.MAX_SNAPSHOTS
import com.otopatronu.data.DatabaseSchema.TABLE_LEDGER
import com.otopatronu.data.DatabaseSchema.TABLE_PROGRESS
import com.otopatronu.data.DatabaseSchema.TABLE_SALES
import com.otopatronu.data.DatabaseSchema.TABLE_SNAPSHOTS
import com.otopatronu.data.DatabaseSchema.TABLE_STATE
import kotlinx.serialization.builtins.ListSerializer

class GameDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION),
    GameStorage {

    override fun onCreate(db: SQLiteDatabase) = DatabaseSchema.createAllTables(db)

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) =
        DatabaseSchema.migrate(db, oldVersion)

    override fun saveStateTransaction(
        state: GameSaveState,
        saveDaySnapshot: Boolean,
        newSale: SoldCarRecord?,
        progress: StoredProgress?
    ) {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val payload = JsonSafe.encode(GameSaveState.serializer(), state)
        val progressJson = progress?.let { JsonSafe.encode(StoredProgress.serializer(), it) }

        db.beginTransaction()
        try {
            saveStateRow(db, payload, now)
            if (newSale != null) DatabaseSchema.insertSaleRow(db, newSale, now)
            if (progressJson != null) saveProgressRow(db, progressJson, now)

            if (saveDaySnapshot) {
                val salesJson = JsonSafe.encode(
                    ListSerializer(SoldCarRecord.serializer()),
                    DatabaseSchema.readSalesHistory(db)
                )
                val snapProgress = progressJson
                    ?: querySinglePayload(db, "SELECT payload FROM $TABLE_PROGRESS WHERE id = 1")
                val snapValues = ContentValues().apply {
                    put("day", state.day)
                    put("payload", payload)
                    put("created_at", now)
                    put("sales_payload", salesJson)
                    put("progress_payload", snapProgress)
                }
                db.insertWithOnConflict(TABLE_SNAPSHOTS, null, snapValues, SQLiteDatabase.CONFLICT_REPLACE)
                db.execSQL(
                    """
                    DELETE FROM $TABLE_SNAPSHOTS
                    WHERE day NOT IN (
                        SELECT day FROM $TABLE_SNAPSHOTS ORDER BY day DESC LIMIT $MAX_SNAPSHOTS
                    )
                    """.trimIndent()
                )
            }

            state.ledger.lastOrNull()?.let { entry ->
                val ledgerValues = ContentValues().apply {
                    put("day", entry.day)
                    put("season", entry.season.name)
                    put("cash_end", entry.cashEnd)
                    put("net_change", entry.netChange)
                    put("income", entry.income)
                    put("expenses", entry.expenses)
                    put("event_title", entry.eventTitle)
                }
                db.insertWithOnConflict(TABLE_LEDGER, null, ledgerValues, SQLiteDatabase.CONFLICT_REPLACE)
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun loadProgress(): StoredProgress? {
        val raw = querySinglePayload(readableDatabase, "SELECT payload FROM $TABLE_PROGRESS WHERE id = 1")
        return JsonSafe.decodeOrNull(StoredProgress.serializer(), raw)
    }

    override fun saveProgress(progress: StoredProgress) {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val raw = JsonSafe.encode(StoredProgress.serializer(), progress)
        db.beginTransaction()
        try {
            saveProgressRow(db, raw, now)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun loadSalesHistory(): List<SoldCarRecord> = DatabaseSchema.readSalesHistory(readableDatabase)

    override fun replaceSalesHistory(records: List<SoldCarRecord>) {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            replaceSalesRows(db, records, now)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun loadState(): GameSaveState? {
        val db = readableDatabase
        val primaryRaw = querySinglePayload(db, "SELECT payload FROM $TABLE_STATE WHERE id = 1")
        if (JsonSafe.validateGameStateJson(primaryRaw)) {
            JsonSafe.decodeOrNull(GameSaveState.serializer(), primaryRaw)?.let { return it }
        }
        db.rawQuery(
            "SELECT payload FROM $TABLE_SNAPSHOTS ORDER BY day DESC LIMIT $MAX_SNAPSHOTS",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val raw = cursor.getString(0)
                if (JsonSafe.validateGameStateJson(raw)) {
                    JsonSafe.decodeOrNull(GameSaveState.serializer(), raw)?.let { return it }
                }
            }
        }
        return null
    }

    override fun listSnapshotDays(): List<Int> {
        val days = mutableListOf<Int>()
        readableDatabase.rawQuery(
            "SELECT day FROM $TABLE_SNAPSHOTS ORDER BY day DESC LIMIT $MAX_SNAPSHOTS",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                days.add(cursor.getInt(0))
            }
        }
        return days
    }

    override fun restoreSnapshot(day: Int): SnapshotRestoreResult? {
        val db = writableDatabase
        var stateRaw: String? = null
        var salesRaw: String? = null
        var progressRaw: String? = null
        db.rawQuery(
            "SELECT payload, sales_payload, progress_payload FROM $TABLE_SNAPSHOTS WHERE day = ?",
            arrayOf(day.toString())
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                stateRaw = cursor.getString(0)
                salesRaw = if (cursor.isNull(1)) null else cursor.getString(1)
                progressRaw = if (cursor.isNull(2)) null else cursor.getString(2)
            }
        }
        if (!JsonSafe.validateGameStateJson(stateRaw)) return null
        val restoredSave = JsonSafe.decodeOrNull(GameSaveState.serializer(), stateRaw) ?: return null
        val restoredSales = salesRaw?.let {
            JsonSafe.decodeOrNull(ListSerializer(SoldCarRecord.serializer()), it)
        }
        val restoredProgress = progressRaw?.let {
            JsonSafe.decodeOrNull(StoredProgress.serializer(), it)
        }

        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            saveStateRow(db, JsonSafe.encode(GameSaveState.serializer(), restoredSave), now)
            if (restoredSales != null) replaceSalesRows(db, restoredSales, now)
            if (restoredProgress != null) {
                saveProgressRow(db, JsonSafe.encode(StoredProgress.serializer(), restoredProgress), now)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        val finalSales = restoredSales ?: DatabaseSchema.readSalesHistory(db)
        return SnapshotRestoreResult(restoredSave, finalSales, restoredProgress)
    }

    override fun resetAll() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_STATE, null, null)
            db.delete(TABLE_SNAPSHOTS, null, null)
            db.delete(TABLE_LEDGER, null, null)
            db.delete(TABLE_SALES, null, null)
            db.delete(TABLE_PROGRESS, null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun saveStateRow(db: SQLiteDatabase, payload: String, now: Long) {
        val values = ContentValues().apply {
            put("id", 1)
            put("payload", payload)
            put("updated_at", now)
        }
        db.insertWithOnConflict(TABLE_STATE, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    private fun saveProgressRow(db: SQLiteDatabase, payload: String, now: Long) {
        val values = ContentValues().apply {
            put("id", 1)
            put("payload", payload)
            put("updated_at", now)
        }
        db.insertWithOnConflict(TABLE_PROGRESS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    private fun replaceSalesRows(db: SQLiteDatabase, records: List<SoldCarRecord>, now: Long) {
        db.delete(TABLE_SALES, null, null)
        records.forEachIndexed { idx, record ->
            DatabaseSchema.insertSaleRow(db, record, now - idx)
        }
    }

    private fun querySinglePayload(
        db: SQLiteDatabase,
        sql: String,
        args: Array<String>? = null
    ): String? {
        db.rawQuery(sql, args).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }
}
