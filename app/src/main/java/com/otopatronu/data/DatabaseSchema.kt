package com.otopatronu.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

internal object DatabaseSchema {
    const val DB_NAME = "oto_patronu.db"
    const val DB_VERSION = 3
    const val TABLE_STATE = "game_state"
    const val TABLE_SNAPSHOTS = "day_snapshots"
    const val TABLE_LEDGER = "ledger_history"
    const val TABLE_SALES = "sales_history"
    const val TABLE_PROGRESS = "player_progress"
    const val MAX_SNAPSHOTS = 5

    fun createAllTables(db: SQLiteDatabase) {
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
                created_at INTEGER NOT NULL,
                sales_payload TEXT,
                progress_payload TEXT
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
        createProgressTable(db)
    }

    fun migrate(db: SQLiteDatabase, oldVersion: Int) {
        if (oldVersion < 2) {
            createSalesHistoryTable(db)
        }
        if (oldVersion < 3) {
            createProgressTable(db)
            addColumnIfMissing(db, TABLE_SNAPSHOTS, "sales_payload", "TEXT")
            addColumnIfMissing(db, TABLE_SNAPSHOTS, "progress_payload", "TEXT")
        }
    }

    fun createSalesHistoryTable(db: SQLiteDatabase) {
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

    fun createProgressTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_PROGRESS (
                id INTEGER PRIMARY KEY CHECK (id = 1),
                payload TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    private fun addColumnIfMissing(db: SQLiteDatabase, table: String, col: String, type: String) {
        var exists = false
        db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            while (cursor.moveToNext()) {
                if (cursor.getString(1) == col) {
                    exists = true
                    break
                }
            }
        }
        if (!exists) {
            db.execSQL("ALTER TABLE $table ADD COLUMN $col $type")
        }
    }

    fun insertSaleRow(db: SQLiteDatabase, sale: SoldCarRecord, now: Long) {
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

    fun readSalesHistory(db: SQLiteDatabase): List<SoldCarRecord> {
        val rows = mutableListOf<SoldCarRecord>()
        db.rawQuery(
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
}
