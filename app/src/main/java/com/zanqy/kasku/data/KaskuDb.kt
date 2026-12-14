package com.zanqy.kasku.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class KaskuDb(context: Context) : SQLiteOpenHelper(context, NAME, null, VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        db.execSQL(
            """CREATE TABLE users(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                pin TEXT NOT NULL,
                role TEXT NOT NULL DEFAULT 'OWNER',
                active INTEGER NOT NULL DEFAULT 1,
                created_at INTEGER NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE categories(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                sort INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE products(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                category_id INTEGER,
                price INTEGER NOT NULL DEFAULT 0,
                cost INTEGER NOT NULL DEFAULT 0,
                stock REAL NOT NULL DEFAULT 0,
                min_stock REAL NOT NULL DEFAULT 0,
                unit TEXT NOT NULL DEFAULT 'pcs',
                barcode TEXT,
                active INTEGER NOT NULL DEFAULT 1,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )"""
        )
        db.execSQL("CREATE INDEX idx_products_active ON products(active)")
        db.execSQL("CREATE INDEX idx_products_category ON products(category_id)")
        db.execSQL(
            """CREATE TABLE customers(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                phone TEXT,
                note TEXT,
                created_at INTEGER NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE shifts(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                opened_at INTEGER NOT NULL,
                closed_at INTEGER,
                opening_cash INTEGER NOT NULL,
                closing_cash INTEGER,
                expected_cash INTEGER,
                variance INTEGER,
                status TEXT NOT NULL,
                opened_by TEXT NOT NULL,
                note TEXT
            )"""
        )
        db.execSQL(
            """CREATE TABLE transactions(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                code TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                shift_id INTEGER,
                cashier TEXT NOT NULL,
                customer_id INTEGER,
                subtotal INTEGER NOT NULL,
                discount INTEGER NOT NULL,
                tax INTEGER NOT NULL,
                total INTEGER NOT NULL,
                paid INTEGER NOT NULL,
                change INTEGER NOT NULL,
                method TEXT NOT NULL,
                order_type TEXT NOT NULL DEFAULT 'DINE_IN',
                note TEXT,
                status TEXT NOT NULL DEFAULT 'PAID'
            )"""
        )
        db.execSQL("CREATE INDEX idx_txn_created ON transactions(created_at)")
        db.execSQL("CREATE INDEX idx_txn_status ON transactions(status)")
        db.execSQL(
            """CREATE TABLE transaction_items(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                transaction_id INTEGER NOT NULL,
                product_id INTEGER,
                name TEXT NOT NULL,
                price INTEGER NOT NULL,
                cost INTEGER NOT NULL,
                qty REAL NOT NULL,
                subtotal INTEGER NOT NULL,
                FOREIGN KEY(transaction_id) REFERENCES transactions(id) ON DELETE CASCADE
            )"""
        )
        db.execSQL("CREATE INDEX idx_item_txn ON transaction_items(transaction_id)")
        db.execSQL(
            """CREATE TABLE stock_moves(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id INTEGER NOT NULL,
                delta REAL NOT NULL,
                type TEXT NOT NULL,
                ref_id INTEGER,
                note TEXT,
                created_at INTEGER NOT NULL
            )"""
        )
        db.execSQL("CREATE INDEX idx_move_product ON stock_moves(product_id)")
        db.execSQL(
            """CREATE TABLE debts(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                customer_id INTEGER NOT NULL,
                transaction_id INTEGER,
                amount INTEGER NOT NULL,
                paid INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                due_at INTEGER,
                status TEXT NOT NULL DEFAULT 'OPEN'
            )"""
        )
        db.execSQL(
            """CREATE TABLE debt_payments(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                debt_id INTEGER NOT NULL,
                amount INTEGER NOT NULL,
                note TEXT,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(debt_id) REFERENCES debts(id) ON DELETE CASCADE
            )"""
        )
        db.execSQL("CREATE TABLE meta(key TEXT PRIMARY KEY, value TEXT NOT NULL)")
        db.execSQL(
            "INSERT INTO categories(name, sort, created_at) VALUES(?,?,?)",
            arrayOf("Umum", 0, now)
        )
        db.execSQL("INSERT INTO meta(key, value) VALUES('txn_day','')")
        db.execSQL("INSERT INTO meta(key, value) VALUES('txn_counter','0')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // v1: no migrations yet
    }

    fun meta(key: String): String? =
        readableDatabase.rawQuery("SELECT value FROM meta WHERE key = ?", arrayOf(key)).use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }

    fun setMeta(key: String, value: String) {
        // UPSERT tidak tersedia di SQLite bawaan Android 8.x (versi < 3.24).
        val db = writableDatabase
        db.execSQL("INSERT OR IGNORE INTO meta(key, value) VALUES(?,?)", arrayOf(key, value))
        db.execSQL("UPDATE meta SET value=? WHERE key=?", arrayOf(value, key))
    }

    companion object {
        const val NAME = "kasku.db"
        const val VERSION = 1
    }
}
