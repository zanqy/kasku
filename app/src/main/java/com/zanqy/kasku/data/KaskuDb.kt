package com.zanqy.kasku.data

import android.content.ContentValues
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
        upgradeToV2(db)
        upgradeToV3(db)
        upgradeToV4(db)
        upgradeToV5(db)
        upgradeToV6(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) upgradeToV2(db)
        if (oldVersion < 3) upgradeToV3(db)
        if (oldVersion < 4) upgradeToV4(db)
        if (oldVersion < 5) upgradeToV5(db)
        if (oldVersion < 6) upgradeToV6(db)
    }

    private fun upgradeToV6(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE IF NOT EXISTS purchases(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            code TEXT NOT NULL,
            supplier TEXT,
            note TEXT,
            total INTEGER NOT NULL DEFAULT 0,
            created_at INTEGER NOT NULL
        )""")
        db.execSQL("""CREATE TABLE IF NOT EXISTS purchase_items(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            purchase_id INTEGER NOT NULL,
            product_id INTEGER,
            name TEXT NOT NULL,
            qty REAL NOT NULL,
            cost INTEGER NOT NULL DEFAULT 0,
            batch_no TEXT,
            expiry_at INTEGER,
            FOREIGN KEY(purchase_id) REFERENCES purchases(id) ON DELETE CASCADE
        )""")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_purchase_items_purchase ON purchase_items(purchase_id)")
    }

    private fun upgradeToV5(db: SQLiteDatabase) {
        addColumn(db, "products", "has_variants", "INTEGER NOT NULL DEFAULT 0")
        addColumn(db, "transaction_items", "variant_id", "INTEGER")
        addColumn(db, "transaction_items", "variant_name", "TEXT")
        addColumn(db, "open_order_items", "variant_id", "INTEGER")
        addColumn(db, "open_order_items", "variant_name", "TEXT")
        db.execSQL("""CREATE TABLE IF NOT EXISTS product_variants(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            product_id INTEGER NOT NULL,
            name TEXT NOT NULL,
            price INTEGER NOT NULL DEFAULT 0,
            cost INTEGER NOT NULL DEFAULT 0,
            stock REAL NOT NULL DEFAULT 0,
            active INTEGER NOT NULL DEFAULT 1,
            created_at INTEGER NOT NULL,
            FOREIGN KEY(product_id) REFERENCES products(id) ON DELETE CASCADE
        )""")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_variants_product ON product_variants(product_id)")
    }

    private fun upgradeToV4(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE IF NOT EXISTS preorders(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            code TEXT NOT NULL,
            customer_name TEXT NOT NULL,
            phone TEXT,
            pickup_at INTEGER,
            note TEXT,
            order_type TEXT NOT NULL DEFAULT 'TAKEAWAY',
            items_json TEXT NOT NULL,
            total INTEGER NOT NULL DEFAULT 0,
            status TEXT NOT NULL DEFAULT 'NEW',
            created_at INTEGER NOT NULL
        )""")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_preorders_status ON preorders(status)")
    }

    private fun upgradeToV3(db: SQLiteDatabase) {
        addColumn(db, "stock_moves", "batch_id", "INTEGER")
        db.execSQL("""CREATE TABLE IF NOT EXISTS product_batches(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            product_id INTEGER NOT NULL,
            batch_no TEXT,
            expiry_at INTEGER,
            supplier TEXT,
            cost INTEGER NOT NULL DEFAULT 0,
            qty REAL NOT NULL DEFAULT 0,
            created_at INTEGER NOT NULL,
            FOREIGN KEY(product_id) REFERENCES products(id) ON DELETE CASCADE
        )""")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_batch_product ON product_batches(product_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_batch_expiry ON product_batches(expiry_at)")
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        if (db.version >= 2) {
            try {
                db.execSQL("UPDATE payment_methods SET is_default=CASE WHEN code='CASH' THEN 1 ELSE 0 END")
            } catch (_: Exception) { }
        }
    }

    private fun addColumn(db: SQLiteDatabase, table: String, col: String, def: String) {
        try { db.execSQL("ALTER TABLE $table ADD COLUMN $col $def") } catch (_: Exception) { }
    }

    private fun upgradeToV2(db: SQLiteDatabase) {
        addColumn(db, "products", "price_takeaway", "INTEGER")
        addColumn(db, "products", "price_delivery", "INTEGER")
        addColumn(db, "products", "track_stock", "INTEGER NOT NULL DEFAULT 1")
        addColumn(db, "products", "allow_decimal", "INTEGER NOT NULL DEFAULT 0")
        addColumn(db, "products", "has_modifiers", "INTEGER NOT NULL DEFAULT 0")
        addColumn(db, "transaction_items", "note", "TEXT")
        addColumn(db, "transaction_items", "discount", "INTEGER NOT NULL DEFAULT 0")
        addColumn(db, "transaction_items", "modifiers_json", "TEXT")

        db.execSQL("""CREATE TABLE IF NOT EXISTS modifier_groups(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            required INTEGER NOT NULL DEFAULT 0,
            multi INTEGER NOT NULL DEFAULT 0,
            min_select INTEGER NOT NULL DEFAULT 0,
            max_select INTEGER NOT NULL DEFAULT 1,
            sort INTEGER NOT NULL DEFAULT 0
        )""")
        db.execSQL("""CREATE TABLE IF NOT EXISTS modifier_options(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            group_id INTEGER NOT NULL,
            name TEXT NOT NULL,
            price INTEGER NOT NULL DEFAULT 0,
            cost INTEGER NOT NULL DEFAULT 0,
            sort INTEGER NOT NULL DEFAULT 0,
            active INTEGER NOT NULL DEFAULT 1,
            FOREIGN KEY(group_id) REFERENCES modifier_groups(id) ON DELETE CASCADE
        )""")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_modopt_group ON modifier_options(group_id)")
        db.execSQL("""CREATE TABLE IF NOT EXISTS product_modifiers(
            product_id INTEGER NOT NULL,
            group_id INTEGER NOT NULL,
            PRIMARY KEY(product_id, group_id)
        )""")
        db.execSQL("""CREATE TABLE IF NOT EXISTS payment_methods(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            code TEXT NOT NULL UNIQUE,
            name TEXT NOT NULL,
            kind TEXT NOT NULL DEFAULT 'OTHER',
            active INTEGER NOT NULL DEFAULT 1,
            is_default INTEGER NOT NULL DEFAULT 0,
            sort INTEGER NOT NULL DEFAULT 0
        )""")
        db.execSQL("""CREATE TABLE IF NOT EXISTS open_orders(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            code TEXT NOT NULL,
            order_type TEXT NOT NULL DEFAULT 'DINE_IN',
            customer_id INTEGER,
            table_no TEXT,
            note TEXT,
            status TEXT NOT NULL DEFAULT 'OPEN',
            created_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            created_by TEXT
        )""")
        db.execSQL("""CREATE TABLE IF NOT EXISTS open_order_items(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            order_id INTEGER NOT NULL,
            product_id INTEGER,
            name TEXT NOT NULL,
            price INTEGER NOT NULL,
            cost INTEGER NOT NULL DEFAULT 0,
            qty REAL NOT NULL,
            discount INTEGER NOT NULL DEFAULT 0,
            note TEXT,
            modifiers_json TEXT,
            FOREIGN KEY(order_id) REFERENCES open_orders(id) ON DELETE CASCADE
        )""")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_open_items_order ON open_order_items(order_id)")
        db.execSQL("""CREATE TABLE IF NOT EXISTS expenses(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            code TEXT NOT NULL,
            category TEXT NOT NULL DEFAULT 'Lainnya',
            description TEXT NOT NULL,
            amount INTEGER NOT NULL,
            method TEXT NOT NULL DEFAULT 'CASH',
            note TEXT,
            deduct_shift INTEGER NOT NULL DEFAULT 1,
            shift_id INTEGER,
            created_at INTEGER NOT NULL
        )""")
        db.execSQL("""CREATE TABLE IF NOT EXISTS reservations(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            phone TEXT,
            at_time INTEGER NOT NULL,
            guests INTEGER NOT NULL DEFAULT 2,
            table_no TEXT,
            note TEXT,
            status TEXT NOT NULL DEFAULT 'PENDING',
            created_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL
        )""")

        val groups = db.rawQuery("SELECT COUNT(*) FROM modifier_groups", null).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        if (groups == 0) seedModifierGroups(db)
        val methods = db.rawQuery("SELECT COUNT(*) FROM payment_methods", null).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        if (methods == 0) {
            seedPaymentMethod(db, "CASH", "Cash", "CASH", 1, 0)
            seedPaymentMethod(db, "QRIS", "QRIS", "QRIS", 0, 1)
            seedPaymentMethod(db, "TRANSFER", "Transfer Bank", "TRANSFER", 0, 2)
            seedPaymentMethod(db, "BON", "Bon", "BON", 0, 3)
        }
    }

    fun seedDefaults() {
        val dbw = writableDatabase
        val groups = dbw.rawQuery("SELECT COUNT(*) FROM modifier_groups", null).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        if (groups == 0) seedModifierGroups(dbw)
        val methods = dbw.rawQuery("SELECT COUNT(*) FROM payment_methods", null).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        if (methods == 0) {
            seedPaymentMethod(dbw, "CASH", "Cash", "CASH", 1, 0)
            seedPaymentMethod(dbw, "QRIS", "QRIS", "QRIS", 0, 1)
            seedPaymentMethod(dbw, "TRANSFER", "Transfer Bank", "TRANSFER", 0, 2)
            seedPaymentMethod(dbw, "BON", "Bon", "BON", 0, 3)
        }
    }

    private fun seedPaymentMethod(db: SQLiteDatabase, code: String, name: String, kind: String, isDefault: Int, sort: Int) {
        db.insert("payment_methods", null, ContentValues().apply {
            put("code", code); put("name", name); put("kind", kind)
            put("active", 1); put("is_default", isDefault); put("sort", sort)
        })
    }

    private fun seedModifierGroups(db: SQLiteDatabase) {
        data class SeedGroup(val name: String, val required: Int, val multi: Int, val min: Int, val max: Int, val opts: List<Pair<String, Long>>)
        val defs = listOf(
            SeedGroup("Level Pedas", 1, 0, 1, 1, listOf(
                "Bocil" to 0L, "Level 0.5" to 2000L, "Level 1" to 2000L, "Level 2" to 3000L,
                "Level 3" to 4000L, "Level 4" to 5000L, "Level 5" to 5500L)),
            SeedGroup("Kuah", 0, 0, 0, 1, listOf("Nyemek" to 0L, "Sedang" to 0L, "Berkuah" to 0L)),
            SeedGroup("Rasa", 0, 1, 0, 5, listOf(
                "Gurih" to 0L, "Manis Gurih" to 0L, "Asin Gurih" to 0L, "Kencur" to 0L, "Keju Creamy" to 0L)),
            SeedGroup("Telur", 0, 0, 0, 1, listOf("Utuh" to 0L, "Orak-arik" to 0L)),
        )
        defs.forEachIndexed { gi, g ->
            val gid = db.insert("modifier_groups", null, ContentValues().apply {
                put("name", g.name); put("required", g.required); put("multi", g.multi)
                put("min_select", g.min); put("max_select", g.max); put("sort", gi)
            })
            g.opts.forEachIndexed { oi, (oname, oprice) ->
                db.insert("modifier_options", null, ContentValues().apply {
                    put("group_id", gid); put("name", oname); put("price", oprice)
                    put("cost", 0); put("sort", oi); put("active", 1)
                })
            }
        }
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
        const val VERSION = 6
    }
}
