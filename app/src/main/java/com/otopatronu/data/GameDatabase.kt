package com.otopatronu.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class GameDatabase(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_STATE (
                id INTEGER PRIMARY KEY CHECK (id = 1),
                payload TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_SNAPSHOTS (
                day INTEGER PRIMARY KEY,
                payload TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_LEDGER (
                day INTEGER PRIMARY KEY,
                season TEXT NOT NULL,
                cash_end INTEGER NOT NULL,
                net_change INTEGER NOT NULL,
                income INTEGER NOT NULL,
                expenses INTEGER NOT NULL,
                event_title TEXT NOT NULL
            )
            """.trimIndent()
        )
        createSalesHistoryTable(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            createSalesHistoryTable(db)
        }
    }

    private fun createSalesHistoryTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_SALES (
                id TEXT PRIMARY KEY,
                day INTEGER NOT NULL,
                brand TEXT NOT NULL,
                model TEXT NOT NULL,
                year INTEGER NOT NULL,
                segment TEXT NOT NULL,
                purchase_price INTEGER NOT NULL,
                expenses INTEGER NOT NULL,
                sale_price INTEGER NOT NULL,
                net_profit INTEGER NOT NULL,
                buyer_name TEXT NOT NULL,
                was_trade_in INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    fun saveStateTransaction(
        state: GameSaveState,
        saveDaySnapshot: Boolean,
        newSale: SoldCarRecord? = null
    ) {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val payload = JsonSafe.encode(GameSaveState.serializer(), state)

        db.beginTransaction()
        try {
            val stateValues = ContentValues().apply {
                put("id", 1)
                put("payload", payload)
                put("updated_at", now)
            }
            db.insertWithOnConflict(TABLE_STATE, null, stateValues, SQLiteDatabase.CONFLICT_REPLACE)

            if (saveDaySnapshot) {
                val snapValues = ContentValues().apply {
                    put("day", state.day)
                    put("payload", payload)
                    put("created_at", now)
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

            if (newSale != null) {
                insertSaleRow(db, newSale, now)
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertSaleRow(db: SQLiteDatabase, sale: SoldCarRecord, now: Long) {
        val values = ContentValues().apply {
            put("id", sale.id)
            put("day", sale.day)
            put("brand", sale.brand)
            put("model", sale.model)
            put("year", sale.year)
            put("segment", sale.segment.name)
            put("purchase_price", sale.purchasePrice)
            put("expenses", sale.expenses)
            put("sale_price", sale.salePrice)
            put("net_profit", sale.netProfit)
            put("buyer_name", sale.buyerName)
            put("was_trade_in", if (sale.wasTradeIn) 1 else 0)
            put("created_at", now)
        }
        db.insertWithOnConflict(TABLE_SALES, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun loadSalesHistory(): List<SoldCarRecord> {
        val rows = mutableListOf<SoldCarRecord>()
        readableDatabase.rawQuery(
            """
            SELECT id, day, brand, model, year, segment, purchase_price, expenses,
                   sale_price, net_profit, buyer_name, was_trade_in
            FROM $TABLE_SALES
            ORDER BY created_at DESC
            LIMIT 250
            """.trimIndent(),
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val segName = cursor.getString(5)
                val segment = VehicleSegment.entries.firstOrNull { it.name == segName }
                    ?: VehicleSegment.EKONOMI
                rows.add(
                    SoldCarRecord(
                        id = cursor.getString(0),
                        day = cursor.getInt(1),
                        brand = cursor.getString(2),
                        model = cursor.getString(3),
                        year = cursor.getInt(4),
                        segment = segment,
                        purchasePrice = cursor.getLong(6),
                        expenses = cursor.getLong(7),
                        salePrice = cursor.getLong(8),
                        netProfit = cursor.getLong(9),
                        buyerName = cursor.getString(10),
                        wasTradeIn = cursor.getInt(11) == 1
                    )
                )
            }
        }
        return rows
    }

    fun replaceSalesHistory(records: List<SoldCarRecord>) {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            db.delete(TABLE_SALES, null, null)
            records.forEachIndexed { idx, record ->
                insertSaleRow(db, record, now - idx)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun loadState(): GameSaveState? {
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

    fun listSnapshotDays(): List<Int> {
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

    fun restoreSnapshot(day: Int): GameSaveState? {
        val raw = querySinglePayload(
            readableDatabase,
            "SELECT payload FROM $TABLE_SNAPSHOTS WHERE day = ?",
            arrayOf(day.toString())
        )
        if (!JsonSafe.validateGameStateJson(raw)) return null
        val restored = JsonSafe.decodeOrNull(GameSaveState.serializer(), raw) ?: return null
        saveStateTransaction(restored, saveDaySnapshot = false)
        return restored
    }

    fun resetAll() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_STATE, null, null)
            db.delete(TABLE_SNAPSHOTS, null, null)
            db.delete(TABLE_LEDGER, null, null)
            db.delete(TABLE_SALES, null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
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

    companion object {
        private const val DB_NAME = "oto_patronu.db"
        private const val DB_VERSION = 2
        private const val TABLE_STATE = "game_state"
        private const val TABLE_SNAPSHOTS = "day_snapshots"
        private const val TABLE_LEDGER = "ledger_history"
        private const val TABLE_SALES = "sales_history"
        private const val MAX_SNAPSHOTS = 5
    }
}
