package com.zanqy.kasku.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.zanqy.kasku.util.asDayKey
import com.zanqy.kasku.util.asDayLabel
import com.zanqy.kasku.util.endOfDay
import com.zanqy.kasku.util.startOfDay
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToLong

class KaskuRepo(context: Context) {
    val db = KaskuDb(context)
    val prefs = Prefs(context)

    // ---------------------------------------------------------------- users
    fun users(): List<User> = db.readableDatabase.rawQuery(
        "SELECT id, name, pin, role, active FROM users ORDER BY active DESC, id ASC", null
    ).use { c -> buildList { while (c.moveToNext()) add(User(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getInt(4) == 1)) } }

    fun setupStore(storeName: String, ownerName: String, pin: String, address: String, phone: String) {
        val now = System.currentTimeMillis()
        val cleanName = ownerName.trim().ifBlank { "Pemilik" }
        db.writableDatabase.execSQL(
            "INSERT INTO users(name, pin, role, active, created_at) VALUES(?,?,?,?,?)",
            arrayOf(cleanName, pin, "OWNER", 1, now)
        )
        prefs.storeName = storeName.trim().ifBlank { "Kasku" }
        prefs.storeAddress = address.trim()
        prefs.storePhone = phone.trim()
        prefs.markOwner()
        val user = users().first()
        prefs.login(user.id, user.name, user.role)
    }

    fun addUser(name: String, pin: String, role: String = "KASIR"): Long {
        val cv = ContentValues().apply {
            put("name", name)
            put("pin", pin)
            put("role", role)
            put("active", 1)
            put("created_at", System.currentTimeMillis())
        }
        return db.writableDatabase.insert("users", null, cv)
    }

    fun updateUserName(userId: Long, name: String) {
        db.writableDatabase.execSQL("UPDATE users SET name=? WHERE id=?", arrayOf(name.trim(), userId))
    }

    fun updatePin(userId: Long, pin: String) {
        db.writableDatabase.execSQL("UPDATE users SET pin=? WHERE id=?", arrayOf(pin, userId))
    }

    fun setUserActive(userId: Long, active: Boolean) {
        db.writableDatabase.execSQL("UPDATE users SET active=? WHERE id=?", arrayOf(if (active) 1 else 0, userId))
    }

    fun authenticate(pin: String): User? =
        users().firstOrNull { it.active && it.pin == pin }

    // ------------------------------------------------------------ categories
    fun categories(): List<Category> = db.readableDatabase.rawQuery(
        """SELECT c.id, c.name, c.sort, (SELECT COUNT(*) FROM products p WHERE p.category_id=c.id AND p.active=1)
           FROM categories c ORDER BY c.sort ASC, c.name ASC""", null
    ).use { c -> buildList { while (c.moveToNext()) add(Category(c.getLong(0), c.getString(1), c.getInt(2), c.getInt(3))) } }

    fun addCategory(name: String): Long {
        val cv = ContentValues().apply {
            put("name", name.trim())
            put("sort", categories().size)
            put("created_at", System.currentTimeMillis())
        }
        return db.writableDatabase.insertWithOnConflict("categories", null, cv, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun renameCategory(id: Long, name: String) {
        db.writableDatabase.execSQL("UPDATE categories SET name=? WHERE id=?", arrayOf(name.trim(), id))
    }

    fun deleteCategory(id: Long) {
        db.writableDatabase.execSQL("UPDATE products SET category_id=NULL WHERE category_id=?", arrayOf(id))
        db.writableDatabase.execSQL("DELETE FROM categories WHERE id=?", arrayOf(id))
    }

    // -------------------------------------------------------------- products
    private val productCols =
        "p.id, p.name, p.category_id, c.name, p.price, p.cost, p.stock, p.min_stock, p.unit, p.barcode, p.active, p.price_takeaway, p.price_delivery, p.track_stock, p.allow_decimal, p.has_modifiers, p.has_variants"

    private fun cursorToProduct(c: Cursor) = Product(
        id = c.getLong(0), name = c.getString(1),
        categoryId = if (c.isNull(2)) null else c.getLong(2),
        categoryName = if (c.isNull(3)) null else c.getString(3),
        price = c.getLong(4), cost = c.getLong(5), stock = c.getDouble(6),
        minStock = c.getDouble(7), unit = c.getString(8),
        barcode = if (c.isNull(9)) null else c.getString(9),
        active = c.getInt(10) == 1,
        priceTakeaway = if (c.isNull(11)) null else c.getLong(11),
        priceDelivery = if (c.isNull(12)) null else c.getLong(12),
        trackStock = c.getInt(13) == 1,
        allowDecimal = c.getInt(14) == 1,
        hasModifiers = c.getInt(15) == 1,
        hasVariants = c.getInt(16) == 1,
    )

    fun products(query: String = "", categoryId: Long? = null, includeInactive: Boolean = false): List<Product> {
        val where = StringBuilder("WHERE 1=1")
        val args = mutableListOf<String>()
        if (!includeInactive) where.append(" AND p.active=1")
        if (categoryId != null) { where.append(" AND p.category_id=?"); args.add(categoryId.toString()) }
        if (query.isNotBlank()) {
            where.append(" AND (p.name LIKE ? OR IFNULL(p.barcode,'') LIKE ?)")
            args.add("%${query.trim()}%"); args.add("%${query.trim()}%")
        }
        return db.readableDatabase.rawQuery(
            "SELECT $productCols FROM products p LEFT JOIN categories c ON c.id=p.category_id $where ORDER BY p.name COLLATE NOCASE ASC",
            args.toTypedArray()
        ).use { c -> buildList { while (c.moveToNext()) add(cursorToProduct(c)) } }
    }

    fun product(id: Long): Product? = db.readableDatabase.rawQuery(
        "SELECT $productCols FROM products p LEFT JOIN categories c ON c.id=p.category_id WHERE p.id=?",
        arrayOf(id.toString())
    ).use { c -> if (c.moveToFirst()) cursorToProduct(c) else null }

    fun saveProduct(p: Product): Long {
        val now = System.currentTimeMillis()
        val cv = ContentValues().apply {
            put("name", p.name.trim())
            put("category_id", p.categoryId)
            put("price", p.price)
            put("cost", p.cost)
            put("stock", p.stock)
            put("min_stock", p.minStock)
            put("unit", p.unit.ifBlank { "pcs" })
            put("barcode", p.barcode?.trim()?.takeIf { it.isNotBlank() })
            put("active", if (p.active) 1 else 0)
            put("price_takeaway", p.priceTakeaway)
            put("price_delivery", p.priceDelivery)
            put("track_stock", if (p.trackStock) 1 else 0)
            put("allow_decimal", if (p.allowDecimal) 1 else 0)
            put("has_modifiers", if (p.hasModifiers) 1 else 0)
            put("has_variants", if (p.hasVariants) 1 else 0)
            put("updated_at", now)
        }
        return if (p.id == 0L) {
            cv.put("created_at", now)
            db.writableDatabase.insert("products", null, cv)
        } else {
            db.writableDatabase.update("products", cv, "id=?", arrayOf(p.id.toString()))
            p.id
        }
    }

    fun setProductActive(id: Long, active: Boolean) {
        db.writableDatabase.execSQL(
            "UPDATE products SET active=?, updated_at=? WHERE id=?",
            arrayOf(if (active) 1 else 0, System.currentTimeMillis(), id)
        )
    }

    fun lowStock(): List<Product> = db.readableDatabase.rawQuery(
        "SELECT $productCols FROM products p LEFT JOIN categories c ON c.id=p.category_id WHERE p.active=1 AND p.min_stock>0 AND p.stock<=p.min_stock ORDER BY (p.stock-p.min_stock) ASC LIMIT 20",
        null
    ).use { c -> buildList { while (c.moveToNext()) add(cursorToProduct(c)) } }

    fun adjustStock(productId: Long, newStock: Double, note: String) {
        val p = product(productId) ?: return
        val delta = newStock - p.stock
        db.writableDatabase.beginTransaction()
        try {
            db.writableDatabase.execSQL("UPDATE products SET stock=?, updated_at=? WHERE id=?", arrayOf(newStock, System.currentTimeMillis(), productId))
            db.writableDatabase.execSQL(
                "INSERT INTO stock_moves(product_id, delta, type, ref_id, note, created_at) VALUES(?,?,?,?,?,?)",
                arrayOf(productId, delta, "ADJUST", null, note, System.currentTimeMillis())
            )
            db.writableDatabase.setTransactionSuccessful()
        } finally { db.writableDatabase.endTransaction() }
    }

    fun stockMoves(productId: Long, limit: Int = 60): List<StockMove> = db.readableDatabase.rawQuery(
        "SELECT id, product_id, delta, type, ref_id, note, created_at, batch_id FROM stock_moves WHERE product_id=? ORDER BY created_at DESC LIMIT ?",
        arrayOf(productId.toString(), limit.toString())
    ).use { c -> buildList { while (c.moveToNext()) add(StockMove(c.getLong(0), c.getLong(1), c.getDouble(2), c.getString(3), if (c.isNull(4)) null else c.getLong(4), if (c.isNull(5)) null else c.getString(5), c.getLong(6), if (c.isNull(7)) null else c.getLong(7))) } }

    fun productBatches(productId: Long, includeEmpty: Boolean = false): List<ProductBatch> {
        val filter = if (includeEmpty) "" else " AND qty>0"
        return db.readableDatabase.rawQuery(
            "SELECT id, product_id, batch_no, expiry_at, supplier, cost, qty, created_at FROM product_batches WHERE product_id=?$filter ORDER BY (expiry_at IS NULL), expiry_at ASC, id ASC",
            arrayOf(productId.toString())
        ).use { c -> buildList { while (c.moveToNext()) add(ProductBatch(c.getLong(0), c.getLong(1), if (c.isNull(2)) null else c.getString(2), if (c.isNull(3)) null else c.getLong(3), if (c.isNull(4)) null else c.getString(4), c.getLong(5), c.getDouble(6), c.getLong(7))) } }
    }

    fun addStock(productId: Long, qty: Double, cost: Long, batchNo: String, expiryAt: Long?, supplier: String, note: String): Boolean {
        if (qty <= 0) return false
        val p = product(productId) ?: return false
        val now = System.currentTimeMillis()
        val dbw = db.writableDatabase
        dbw.beginTransaction()
        try {
            dbw.execSQL("UPDATE products SET stock=stock+?, cost=CASE WHEN ?>0 THEN ? ELSE cost END, updated_at=? WHERE id=?",
                arrayOf(qty, cost, cost, now, productId))
            val batchId = dbw.insert("product_batches", null, ContentValues().apply {
                put("product_id", productId); put("batch_no", batchNo.takeIf { it.isNotBlank() })
                put("expiry_at", expiryAt); put("supplier", supplier.takeIf { it.isNotBlank() })
                put("cost", if (cost > 0) cost else p.cost); put("qty", qty); put("created_at", now)
            })
            dbw.execSQL(
                "INSERT INTO stock_moves(product_id, delta, type, ref_id, note, created_at, batch_id) VALUES(?,?,?,?,?,?,?)",
                arrayOf(productId, qty, "STOCK_IN", null, (if (note.isNotBlank()) note else "Tambah stok").take(80), now, batchId)
            )
            dbw.setTransactionSuccessful()
            return true
        } catch (_: Exception) {
            return false
        } finally { dbw.endTransaction() }
    }

    private fun consumeBatches(dbw: SQLiteDatabase, productId: Long, qty: Double, txnId: Long, code: String, now: Long) {
        var remaining = qty
        val rows = dbw.rawQuery(
            "SELECT id, qty FROM product_batches WHERE product_id=? AND qty>0 ORDER BY (expiry_at IS NULL), expiry_at ASC, id ASC",
            arrayOf(productId.toString())
        ).use { c -> buildList { while (c.moveToNext()) add(c.getLong(0) to c.getDouble(1)) } }
        rows.forEach { (bid, bq) ->
            if (remaining > 0) {
                val take = minOf(bq, remaining)
                dbw.execSQL("UPDATE product_batches SET qty=qty-? WHERE id=?", arrayOf(take, bid))
                dbw.execSQL(
                    "INSERT INTO stock_moves(product_id, delta, type, ref_id, note, created_at, batch_id) VALUES(?,?,?,?,?,?,?)",
                    arrayOf(productId, -take, "SALE", txnId, code, now, bid)
                )
                remaining -= take
            }
        }
        if (remaining > 0) {
            dbw.execSQL(
                "INSERT INTO stock_moves(product_id, delta, type, ref_id, note, created_at) VALUES(?,?,?,?,?,?)",
                arrayOf(productId, -remaining, "SALE", txnId, code, now)
            )
        }
    }

    // ------------------------------------------------------------- customers
    fun customers(): List<Customer> = db.readableDatabase.rawQuery(
        """SELECT c.id, c.name, c.phone, c.note,
              IFNULL((SELECT SUM(total) FROM transactions t WHERE t.customer_id=c.id AND t.status='PAID'),0) AS spent,
              IFNULL((SELECT SUM(amount-paid) FROM debts d WHERE d.customer_id=c.id AND d.status='OPEN'),0) AS debt
           FROM customers c ORDER BY c.name COLLATE NOCASE""", null
    ).use { c -> buildList { while (c.moveToNext()) add(Customer(c.getLong(0), c.getString(1), if (c.isNull(2)) null else c.getString(2), if (c.isNull(3)) null else c.getString(3), c.getLong(4), c.getLong(5))) } }

    fun saveCustomer(c: Customer): Long {
        val cv = ContentValues().apply {
            put("name", c.name.trim())
            put("phone", c.phone?.trim()?.takeIf { it.isNotBlank() })
            put("note", c.note?.trim()?.takeIf { it.isNotBlank() })
        }
        return if (c.id == 0L) {
            cv.put("created_at", System.currentTimeMillis())
            db.writableDatabase.insert("customers", null, cv)
        } else {
            db.writableDatabase.update("customers", cv, "id=?", arrayOf(c.id.toString()))
            c.id
        }
    }

    // ---------------------------------------------------------------- shifts
    private fun cursorToShift(c: Cursor) = Shift(
        id = c.getLong(0), openedAt = c.getLong(1),
        closedAt = if (c.isNull(2)) null else c.getLong(2),
        openingCash = c.getLong(3),
        closingCash = if (c.isNull(4)) null else c.getLong(4),
        expectedCash = if (c.isNull(5)) null else c.getLong(5),
        variance = if (c.isNull(6)) null else c.getLong(6),
        status = c.getString(7), openedBy = c.getString(8),
        note = if (c.isNull(9)) null else c.getString(9),
    )

    fun shifts(limit: Int = 30): List<Shift> = db.readableDatabase.rawQuery(
        "SELECT id, opened_at, closed_at, opening_cash, closing_cash, expected_cash, variance, status, opened_by, note FROM shifts ORDER BY opened_at DESC LIMIT ?",
        arrayOf(limit.toString())
    ).use { c -> buildList { while (c.moveToNext()) add(cursorToShift(c)) } }

    fun activeShift(): Shift? = db.readableDatabase.rawQuery(
        "SELECT id, opened_at, closed_at, opening_cash, closing_cash, expected_cash, variance, status, opened_by, note FROM shifts WHERE status='OPEN' ORDER BY id DESC LIMIT 1",
        null
    ).use { c -> if (c.moveToFirst()) cursorToShift(c) else null }

    fun openShift(openingCash: Long, name: String, note: String): Long {
        val cv = ContentValues().apply {
            put("opened_at", System.currentTimeMillis())
            put("opening_cash", openingCash)
            put("status", "OPEN")
            put("opened_by", name)
            put("note", note.takeIf { it.isNotBlank() })
        }
        return db.writableDatabase.insert("shifts", null, cv)
    }

    fun closeShift(shiftId: Long, closingCash: Long, note: String): Shift? {
        val shift = shifts().firstOrNull { it.id == shiftId } ?: return null
        val expected = cashExpected(shift)
        val variance = closingCash - expected
        db.writableDatabase.execSQL(
            "UPDATE shifts SET closed_at=?, closing_cash=?, expected_cash=?, variance=?, status='CLOSED', note=? WHERE id=?",
            arrayOf(System.currentTimeMillis(), closingCash, expected, variance, note.takeIf { it.isNotBlank() } ?: shift.note, shiftId)
        )
        return shifts().firstOrNull { it.id == shiftId }
    }

    fun cashExpected(shift: Shift): Long {
        val cashSales = scalarLong(
            "SELECT IFNULL(SUM(total),0) FROM transactions WHERE shift_id=? AND method='CASH' AND status IN ('PAID','REFUND')",
            arrayOf(shift.id.toString())
        )
        val cashExpenses = scalarLong(
            "SELECT IFNULL(SUM(amount),0) FROM expenses WHERE shift_id=? AND deduct_shift=1 AND method='CASH'",
            arrayOf(shift.id.toString())
        )
        return shift.openingCash + cashSales - cashExpenses
    }

    fun shiftStats(shiftId: Long): Triple<Long, Long, Int> {
        val cash = scalarLong("SELECT IFNULL(SUM(total),0) FROM transactions WHERE shift_id=? AND method='CASH' AND status='PAID'", arrayOf(shiftId.toString()))
        val nonCash = scalarLong("SELECT IFNULL(SUM(total),0) FROM transactions WHERE shift_id=? AND method<>'CASH' AND status='PAID'", arrayOf(shiftId.toString()))
        val count = scalarLong("SELECT COUNT(*) FROM transactions WHERE shift_id=? AND status='PAID'", arrayOf(shiftId.toString())).toInt()
        return Triple(cash, nonCash, count)
    }

    // ------------------------------------------------------------ transactions
    private fun nextTxnCode(): String {
        val day = System.currentTimeMillis().asDayKey()
        db.writableDatabase.beginTransaction()
        try {
            val oldDay = db.meta("txn_day") ?: ""
            var counter = (db.meta("txn_counter") ?: "0").toIntOrNull() ?: 0
            if (oldDay != day) counter = 0
            counter++
            db.setMeta("txn_day", day)
            db.setMeta("txn_counter", counter.toString())
            db.writableDatabase.setTransactionSuccessful()
            val compact = day.replace("-", "").substring(2)
            return "KS-$compact-${counter.toString().padStart(3, '0')}"
        } finally { db.writableDatabase.endTransaction() }
    }

    fun variants(productId: Long): List<ProductVariant> = db.readableDatabase.rawQuery(
        "SELECT id, product_id, name, price, cost, stock, active, created_at FROM product_variants WHERE product_id=? ORDER BY id ASC",
        arrayOf(productId.toString())
    ).use { c -> buildList { while (c.moveToNext()) add(ProductVariant(c.getLong(0), c.getLong(1), c.getString(2), c.getLong(3), c.getLong(4), c.getDouble(5), c.getInt(6) == 1, c.getLong(7))) } }

    fun variant(id: Long): ProductVariant? = db.readableDatabase.rawQuery(
        "SELECT id, product_id, name, price, cost, stock, active, created_at FROM product_variants WHERE id=?",
        arrayOf(id.toString())
    ).use { c -> if (c.moveToFirst()) ProductVariant(c.getLong(0), c.getLong(1), c.getString(2), c.getLong(3), c.getLong(4), c.getDouble(5), c.getInt(6) == 1, c.getLong(7)) else null }

    fun saveVariant(v: ProductVariant): Long {
        val cv = ContentValues().apply {
            put("product_id", v.productId); put("name", v.name.trim()); put("price", v.price)
            put("cost", v.cost); put("stock", v.stock); put("active", if (v.active) 1 else 0)
        }
        return if (v.id == 0L) {
            cv.put("created_at", System.currentTimeMillis())
            db.writableDatabase.insert("product_variants", null, cv)
        } else {
            db.writableDatabase.update("product_variants", cv, "id=?", arrayOf(v.id.toString()))
            v.id
        }
    }

    fun deleteVariant(id: Long) { db.writableDatabase.execSQL("DELETE FROM product_variants WHERE id=?", arrayOf(id)) }

    fun unitPrice(p: Product, orderType: String): Long = when (orderType) {
        "TAKEAWAY" -> p.priceTakeaway ?: p.price
        "DELIVERY" -> p.priceDelivery ?: p.price
        else -> p.price
    }

    fun cartLineGross(line: CartLine, orderType: String): Long {
        val unit = (line.variantPrice ?: unitPrice(line.product, orderType)) + line.modifiers.sumOf { it.price }
        return (unit * line.qty).roundToLong()
    }

    fun cartLineNet(line: CartLine, orderType: String): Long =
        (cartLineGross(line, orderType) - line.discount.coerceAtLeast(0)).coerceAtLeast(0)

    private fun modifiersJson(mods: List<SelectedModifier>): String? {
        if (mods.isEmpty()) return null
        val arr = JSONArray()
        mods.forEach { m ->
            arr.put(JSONObject().apply {
                put("group", m.groupName); put("option", m.optionName); put("price", m.price)
            })
        }
        return arr.toString()
    }

    fun createSale(
        cart: List<CartLine>,
        discountValue: Long,
        discountPercent: Boolean,
        method: String,
        paid: Long,
        customerId: Long?,
        orderType: String,
        note: String,
        cashier: String,
        openOrderId: Long? = null,
    ): TxnWithLines? {
        if (cart.isEmpty()) return null
        val subtotal = cart.sumOf { cartLineGross(it, orderType) }
        val itemDiscount = cart.sumOf { it.discount.coerceAtLeast(0) }
        val afterItem = (subtotal - itemDiscount).coerceAtLeast(0)
        val orderDiscount = if (discountPercent) (afterItem * discountValue / 100.0).roundToLong() else discountValue.coerceAtMost(afterItem)
        val discount = itemDiscount + orderDiscount
        val base = (subtotal - discount).coerceAtLeast(0)
        val tax = if (prefs.taxEnabled) (base * prefs.taxPercent / 100.0).roundToLong() else 0L
        var total = base + tax
        if (prefs.roundTo100) total = ((total + 99) / 100) * 100
        val change = (paid - total).coerceAtLeast(0)
        val now = System.currentTimeMillis()
        val shiftId = activeShift()?.id
        val dbw = db.writableDatabase
        dbw.beginTransaction()
        try {
            val code = nextTxnCode()
            val cv = ContentValues().apply {
                put("code", code)
                put("created_at", now)
                put("shift_id", shiftId)
                put("cashier", cashier)
                put("customer_id", customerId)
                put("subtotal", subtotal)
                put("discount", discount)
                put("tax", tax)
                put("total", total)
                put("paid", paid)
                put("change", change)
                put("method", method)
                put("order_type", orderType)
                put("note", note.takeIf { it.isNotBlank() })
                put("status", "PAID")
            }
            val txnId = dbw.insert("transactions", null, cv)
            cart.forEach { line ->
                val unit = (line.variantPrice ?: unitPrice(line.product, orderType)) + line.modifiers.sumOf { it.price }
                val lineCost = line.variantCost ?: line.product.cost
                val gross = (unit * line.qty).roundToLong()
                val lineDisc = line.discount.coerceIn(0, gross)
                dbw.execSQL(
                    "INSERT INTO transaction_items(transaction_id, product_id, name, price, cost, qty, subtotal, note, discount, modifiers_json, variant_id, variant_name) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)",
                    arrayOf(txnId, line.product.id, line.product.name, unit, lineCost, line.qty, gross,
                        line.note.takeIf { it.isNotBlank() }, lineDisc, modifiersJson(line.modifiers), line.variantId, line.variantName)
                )
                if (line.product.trackStock) {
                    dbw.execSQL(
                        "UPDATE products SET stock=stock-?, updated_at=? WHERE id=?",
                        arrayOf(line.qty, now, line.product.id)
                    )
                    if (line.variantId != null) {
                        dbw.execSQL("UPDATE product_variants SET stock=stock-? WHERE id=?", arrayOf(line.qty, line.variantId))
                    } else {
                        consumeBatches(dbw, line.product.id, line.qty, txnId, code, now)
                    }
                }
            }
            if (method == "BON" && customerId != null && total - paid > 0) {
                dbw.execSQL(
                    "INSERT INTO debts(customer_id, transaction_id, amount, paid, created_at, due_at, status) VALUES(?,?,?,?,?,NULL,'OPEN')",
                    arrayOf(customerId, txnId, total, paid, now)
                )
            }
            if (openOrderId != null) {
                dbw.execSQL("DELETE FROM open_orders WHERE id=?", arrayOf(openOrderId))
            }
            dbw.setTransactionSuccessful()
            return txnDetail(txnId)
        } finally { dbw.endTransaction() }
    }

    fun transactions(limit: Int = 100, from: Long = 0, to: Long = Long.MAX_VALUE, onlyPaid: Boolean = true): List<Txn> {
        val status = if (onlyPaid) "AND t.status='PAID'" else "AND t.status IN ('PAID','REFUND')"
        return db.readableDatabase.rawQuery(
            """SELECT t.id, t.code, t.created_at, t.shift_id, t.cashier, t.customer_id, c.name,
                      t.subtotal, t.discount, t.tax, t.total, t.paid, t.change, t.method, t.order_type, t.note, t.status
               FROM transactions t LEFT JOIN customers c ON c.id=t.customer_id
               WHERE t.created_at BETWEEN ? AND ? $status ORDER BY t.created_at DESC LIMIT ?""",
            arrayOf(from.toString(), to.toString(), limit.toString())
        ).use { c -> buildList { while (c.moveToNext()) add(cursorToTxn(c)) } }
    }

    private fun cursorToTxn(c: Cursor) = Txn(
        id = c.getLong(0), code = c.getString(1), createdAt = c.getLong(2),
        shiftId = if (c.isNull(3)) null else c.getLong(3), cashier = c.getString(4),
        customerId = if (c.isNull(5)) null else c.getLong(5),
        customerName = if (c.isNull(6)) null else c.getString(6),
        subtotal = c.getLong(7), discount = c.getLong(8), tax = c.getLong(9),
        total = c.getLong(10), paid = c.getLong(11), change = c.getLong(12),
        method = c.getString(13), orderType = c.getString(14),
        note = if (c.isNull(15)) null else c.getString(15), status = c.getString(16),
    )

    fun txnDetail(id: Long): TxnWithLines? {
        val txn = db.readableDatabase.rawQuery(
            """SELECT t.id, t.code, t.created_at, t.shift_id, t.cashier, t.customer_id, c.name,
                      t.subtotal, t.discount, t.tax, t.total, t.paid, t.change, t.method, t.order_type, t.note, t.status
               FROM transactions t LEFT JOIN customers c ON c.id=t.customer_id WHERE t.id=?""",
            arrayOf(id.toString())
        ).use { c -> if (c.moveToFirst()) cursorToTxn(c) else null } ?: return null
        val lines = db.readableDatabase.rawQuery(
            "SELECT id, transaction_id, product_id, name, price, cost, qty, subtotal, note, discount, modifiers_json, variant_id, variant_name FROM transaction_items WHERE transaction_id=? ORDER BY id",
            arrayOf(id.toString())
        ).use { c ->
            buildList {
                while (c.moveToNext()) add(
                    TxnLine(c.getLong(0), c.getLong(1), if (c.isNull(2)) null else c.getLong(2), c.getString(3),
                        c.getLong(4), c.getLong(5), c.getDouble(6), c.getLong(7),
                        if (c.isNull(8)) null else c.getString(8), c.getLong(9),
                        if (c.isNull(10)) null else c.getString(10),
                        if (c.isNull(11)) null else c.getLong(11),
                        if (c.isNull(12)) null else c.getString(12))
                )
            }
        }
        return TxnWithLines(txn, lines)
    }

    fun refund(txnId: Long, reason: String): Boolean {
        val original = txnDetail(txnId) ?: return false
        if (original.txn.status != "PAID") return false
        val now = System.currentTimeMillis()
        val dbw = db.writableDatabase
        dbw.beginTransaction()
        try {
            dbw.execSQL("UPDATE transactions SET status='REFUNDED' WHERE id=?", arrayOf(txnId))
            val cv = ContentValues().apply {
                put("code", "RF-" + original.txn.code.removePrefix("KS-"))
                put("created_at", now)
                put("shift_id", original.txn.shiftId)
                put("cashier", original.txn.cashier)
                put("customer_id", original.txn.customerId)
                put("subtotal", -original.txn.subtotal)
                put("discount", -original.txn.discount)
                put("tax", -original.txn.tax)
                put("total", -original.txn.total)
                put("paid", -original.txn.total)
                put("change", 0)
                put("method", original.txn.method)
                put("order_type", original.txn.orderType)
                put("note", reason.takeIf { it.isNotBlank() })
                put("status", "REFUND")
            }
            val refundId = dbw.insert("transactions", null, cv)
            original.lines.forEach { line ->
                dbw.execSQL(
                    "INSERT INTO transaction_items(transaction_id, product_id, name, price, cost, qty, subtotal, variant_id, variant_name) VALUES(?,?,?,?,?,?,?,?,?)",
                    arrayOf(refundId, line.productId, line.name, line.price, line.cost, -line.qty, -line.subtotal, line.variantId, line.variantName)
                )
                if (line.productId != null && (product(line.productId)?.trackStock ?: true)) {
                    dbw.execSQL("UPDATE products SET stock=stock+?, updated_at=? WHERE id=?", arrayOf(line.qty, now, line.productId))
                    if (line.variantId != null) {
                        dbw.execSQL("UPDATE product_variants SET stock=stock+? WHERE id=?", arrayOf(line.qty, line.variantId))
                        dbw.execSQL(
                            "INSERT INTO stock_moves(product_id, delta, type, ref_id, note, created_at) VALUES(?,?,?,?,?,?)",
                            arrayOf(line.productId, line.qty, "REFUND", refundId, original.txn.code, now)
                        )
                        return@forEach
                    }
                    val restores = dbw.rawQuery(
                        "SELECT batch_id, SUM(-delta) FROM stock_moves WHERE ref_id=? AND product_id=? AND type='SALE' AND batch_id IS NOT NULL AND delta<0 GROUP BY batch_id",
                        arrayOf(txnId.toString(), line.productId.toString())
                    ).use { c -> buildList { while (c.moveToNext()) add(c.getLong(0) to c.getDouble(1)) } }
                    var restored = 0.0
                    restores.forEach { (bid, q) ->
                        dbw.execSQL("UPDATE product_batches SET qty=qty+? WHERE id=?", arrayOf(q, bid))
                        dbw.execSQL(
                            "INSERT INTO stock_moves(product_id, delta, type, ref_id, note, created_at, batch_id) VALUES(?,?,?,?,?,?,?)",
                            arrayOf(line.productId, q, "REFUND", refundId, original.txn.code, now, bid)
                        )
                        restored += q
                    }
                    if (line.qty - restored > 0.001) {
                        dbw.execSQL(
                            "INSERT INTO stock_moves(product_id, delta, type, ref_id, note, created_at) VALUES(?,?,?,?,?,?)",
                            arrayOf(line.productId, line.qty - restored, "REFUND", refundId, original.txn.code, now)
                        )
                    }
                }
            }
            dbw.setTransactionSuccessful()
            return true
        } finally { dbw.endTransaction() }
    }

    // ---------------------------------------------------------------- reports
    fun dashboard(): DashboardData {
        val from = startOfDay()
        val to = endOfDay()
        val todayTotal = scalarLong(
            "SELECT IFNULL(SUM(total),0) FROM transactions WHERE created_at BETWEEN ? AND ? AND status IN ('PAID','REFUND')",
            arrayOf(from.toString(), to.toString())
        )
        val todayCount = scalarLong(
            "SELECT COUNT(*) FROM transactions WHERE created_at BETWEEN ? AND ? AND status='PAID'",
            arrayOf(from.toString(), to.toString())
        ).toInt()
        val todayItems = scalarDouble(
            """SELECT IFNULL(SUM(i.qty),0) FROM transaction_items i JOIN transactions t ON t.id=i.transaction_id
               WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND')""",
            arrayOf(from.toString(), to.toString())
        )
        val monthStart = android.text.format.DateFormat.format("yyyy-MM-01", startOfDay()).toString().let { _ ->
            java.util.Calendar.getInstance().apply {
                timeInMillis = startOfDay()
                set(java.util.Calendar.DAY_OF_MONTH, 1)
            }.timeInMillis
        }
        val monthTotal = scalarLong(
            "SELECT IFNULL(SUM(total),0) FROM transactions WHERE created_at >= ? AND status IN ('PAID','REFUND')",
            arrayOf(monthStart.toString())
        )
        val top = db.readableDatabase.rawQuery(
            """SELECT i.name, IFNULL(SUM(i.subtotal),0) amt, IFNULL(SUM(i.qty),0) qty
               FROM transaction_items i JOIN transactions t ON t.id=i.transaction_id
               WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND')
               GROUP BY i.name ORDER BY qty DESC LIMIT 4""",
            arrayOf(from.toString(), to.toString())
        ).use { c -> buildList { while (c.moveToNext()) add(NamedAmount(c.getString(0), c.getLong(1), c.getDouble(2))) } }
        return DashboardData(todayTotal, todayCount, todayItems, monthTotal, lowStock(), transactions(6), top)
    }

    fun report(from: Long, to: Long): ReportData {
        val total = scalarLong(
            "SELECT IFNULL(SUM(total),0) FROM transactions WHERE created_at BETWEEN ? AND ? AND status IN ('PAID','REFUND')",
            arrayOf(from.toString(), to.toString())
        )
        val count = scalarLong(
            "SELECT COUNT(*) FROM transactions WHERE created_at BETWEEN ? AND ? AND status='PAID'",
            arrayOf(from.toString(), to.toString())
        ).toInt()
        val items = scalarDouble(
            """SELECT IFNULL(SUM(i.qty),0) FROM transaction_items i JOIN transactions t ON t.id=i.transaction_id
               WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND')""",
            arrayOf(from.toString(), to.toString())
        )
        val profit = scalarLong(
            """SELECT IFNULL(SUM((i.price-i.cost)*i.qty),0) FROM transaction_items i JOIN transactions t ON t.id=i.transaction_id
               WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND')""",
            arrayOf(from.toString(), to.toString())
        )
        val dayMap = db.readableDatabase.rawQuery(
            """SELECT strftime('%Y-%m-%d', t.created_at/1000, 'unixepoch', 'localtime') day,
                      IFNULL(SUM(t.total),0) total, COUNT(*) cnt
               FROM transactions t WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND')
               GROUP BY day ORDER BY day ASC""",
            arrayOf(from.toString(), to.toString())
        ).use { c ->
            val map = mutableMapOf<String, Pair<Long, Int>>()
            while (c.moveToNext()) map[c.getString(0)] = c.getLong(1) to c.getInt(2)
            map
        }
        val byDay = mutableListOf<DayPoint>()
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = from
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val keyFmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val labelFmt = java.text.SimpleDateFormat("d MMM", java.util.Locale("id", "ID"))
        var guard = 0
        while (cal.timeInMillis <= to && guard < 40) {
            val key = keyFmt.format(cal.time)
            val entry = dayMap[key]
            byDay.add(DayPoint(labelFmt.format(cal.time), entry?.first ?: 0L, entry?.second ?: 0))
            cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            guard++
        }
        val topProducts = db.readableDatabase.rawQuery(
            """SELECT i.name, IFNULL(SUM(i.subtotal),0), IFNULL(SUM(i.qty),0) FROM transaction_items i
               JOIN transactions t ON t.id=i.transaction_id
               WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND')
               GROUP BY i.name ORDER BY SUM(i.qty) DESC LIMIT 8""",
            arrayOf(from.toString(), to.toString())
        ).use { c -> buildList { while (c.moveToNext()) add(NamedAmount(c.getString(0), c.getLong(1), c.getDouble(2))) } }
        val byCategory = db.readableDatabase.rawQuery(
            """SELECT IFNULL(c.name,'Tanpa kategori'), IFNULL(SUM(i.subtotal),0), IFNULL(SUM(i.qty),0)
               FROM transaction_items i JOIN transactions t ON t.id=i.transaction_id
               LEFT JOIN products p ON p.id=i.product_id LEFT JOIN categories c ON c.id=p.category_id
               WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND')
               GROUP BY c.name ORDER BY SUM(i.subtotal) DESC""",
            arrayOf(from.toString(), to.toString())
        ).use { c -> buildList { while (c.moveToNext()) add(NamedAmount(c.getString(0), c.getLong(1), c.getDouble(2))) } }
        val byMethod = db.readableDatabase.rawQuery(
            """SELECT method, IFNULL(SUM(total),0), COUNT(*) FROM transactions
               WHERE created_at BETWEEN ? AND ? AND status IN ('PAID','REFUND')
               GROUP BY method ORDER BY SUM(total) DESC""",
            arrayOf(from.toString(), to.toString())
        ).use { c -> buildList { while (c.moveToNext()) add(NamedAmount(c.getString(0), c.getLong(1), c.getInt(2).toDouble())) } }
        return ReportData(from, to, total, count, items, profit, if (count > 0) total / count else 0, byDay, topProducts, byCategory, byMethod)
    }

    // ------------------------------------------------------------------ debts
    fun debts(onlyOpen: Boolean = true): List<Debt> {
        val filter = if (onlyOpen) "AND d.status='OPEN'" else ""
        return db.readableDatabase.rawQuery(
            """SELECT d.id, d.customer_id, c.name, d.transaction_id, d.amount, d.paid, d.created_at, d.due_at, d.status
               FROM debts d JOIN customers c ON c.id=d.customer_id WHERE 1=1 $filter ORDER BY d.created_at DESC""", null
        ).use { c ->
            buildList {
                while (c.moveToNext()) add(Debt(c.getLong(0), c.getLong(1), c.getString(2),
                    if (c.isNull(3)) null else c.getLong(3), c.getLong(4), c.getLong(5), c.getLong(6),
                    if (c.isNull(7)) null else c.getLong(7), c.getString(8)))
            }
        }
    }

    fun payDebt(debtId: Long, amount: Long) {
        val dbw = db.writableDatabase
        dbw.beginTransaction()
        try {
            dbw.execSQL("INSERT INTO debt_payments(debt_id, amount, created_at) VALUES(?,?,?)", arrayOf(debtId, amount, System.currentTimeMillis()))
            dbw.execSQL("UPDATE debts SET paid=paid+? WHERE id=?", arrayOf(amount, debtId))
            dbw.execSQL("UPDATE debts SET status='PAID' WHERE id=? AND paid>=amount", arrayOf(debtId))
            dbw.setTransactionSuccessful()
        } finally { dbw.endTransaction() }
    }

    // ------------------------------------------------------------- stock list
    fun stockOverview(): List<Product> = products(includeInactive = false)

    // ------------------------------------------------------------------ misc
    private fun scalarLong(sql: String, args: Array<String>): Long =
        db.readableDatabase.rawQuery(sql, args).use { c -> if (c.moveToFirst()) c.getLong(0) else 0L }

    private fun scalarDouble(sql: String, args: Array<String>): Double =
        db.readableDatabase.rawQuery(sql, args).use { c -> if (c.moveToFirst()) c.getDouble(0) else 0.0 }

    fun countProducts(): Int = scalarLong("SELECT COUNT(*) FROM products WHERE active=1", emptyArray()).toInt()

    // ------------------------------------------------------------- modifiers
    fun allModifierGroups(): List<ModifierGroup> {
        val groups = mutableListOf<ModifierGroup>()
        val opts = mutableMapOf<Long, MutableList<ModifierOption>>()
        db.readableDatabase.rawQuery(
            "SELECT id, group_id, name, price, cost FROM modifier_options WHERE active=1 ORDER BY sort, id", null
        ).use { c ->
            while (c.moveToNext()) {
                val gid = c.getLong(1)
                opts.getOrPut(gid) { mutableListOf() }.add(ModifierOption(c.getLong(0), gid, c.getString(2), c.getLong(3), c.getLong(4)))
            }
        }
        db.readableDatabase.rawQuery(
            "SELECT id, name, required, multi, min_select, max_select FROM modifier_groups ORDER BY sort, id", null
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                groups.add(ModifierGroup(id, c.getString(1), c.getInt(2) == 1, c.getInt(3) == 1,
                    c.getInt(4), c.getInt(5), opts[id] ?: emptyList()))
            }
        }
        return groups
    }

    fun productModifierGroupIds(productId: Long): List<Long> =
        db.readableDatabase.rawQuery("SELECT group_id FROM product_modifiers WHERE product_id=?", arrayOf(productId.toString()))
            .use { c -> buildList { while (c.moveToNext()) add(c.getLong(0)) } }

    fun setProductModifierGroups(productId: Long, groupIds: List<Long>) {
        val dbw = db.writableDatabase
        dbw.beginTransaction()
        try {
            dbw.execSQL("DELETE FROM product_modifiers WHERE product_id=?", arrayOf(productId))
            groupIds.forEach { gid ->
                dbw.execSQL("INSERT OR IGNORE INTO product_modifiers(product_id, group_id) VALUES(?,?)", arrayOf(productId, gid))
            }
            dbw.setTransactionSuccessful()
        } finally { dbw.endTransaction() }
    }

    fun modifierGroupsForProduct(productId: Long): List<ModifierGroup> {
        val all = allModifierGroups()
        val ids = productModifierGroupIds(productId).toSet()
        // produk bertanda modifier tanpa pemetaan memakai semua grup default
        return if (ids.isEmpty()) all else all.filter { it.id in ids }
    }

    // -------------------------------------------------------- payment methods
    private fun cursorToMethod(c: Cursor) = PaymentMethod(
        c.getLong(0), c.getString(1), c.getString(2), c.getString(3),
        c.getInt(4) == 1, c.getInt(5) == 1, c.getInt(6),
    )

    fun paymentMethods(includeInactive: Boolean = false): List<PaymentMethod> {
        val where = if (includeInactive) "" else "WHERE active=1"
        return db.readableDatabase.rawQuery(
            "SELECT id, code, name, kind, active, is_default, sort FROM payment_methods $where ORDER BY sort, id", null
        ).use { c -> buildList { while (c.moveToNext()) add(cursorToMethod(c)) } }
    }

    fun addPaymentMethod(name: String): Long {
        val clean = name.trim().uppercase().replace(Regex("[^A-Z0-9]+"), "_").ifBlank { "METODE" }
        val code = if (paymentMethods(true).any { it.code == clean }) "${clean}_${System.currentTimeMillis() % 1000}" else clean
        val sort = (paymentMethods(true).maxOfOrNull { it.sort } ?: 0) + 1
        return db.writableDatabase.insert("payment_methods", null, ContentValues().apply {
            put("code", code); put("name", name.trim()); put("kind", "OTHER")
            put("active", 1); put("is_default", 0); put("sort", sort)
        })
    }

    fun setPaymentMethodActive(id: Long, active: Boolean) {
        // minimal satu metode harus tetap aktif
        val count = scalarLong("SELECT COUNT(*) FROM payment_methods WHERE active=1", emptyArray()).toInt()
        if (!active) {
            val target = paymentMethods(true).firstOrNull { it.id == id }
            if (target?.active == true && count <= 1) return
        }
        db.writableDatabase.execSQL("UPDATE payment_methods SET active=? WHERE id=?", arrayOf(if (active) 1 else 0, id))
    }

    // ------------------------------------------------------------ open orders
    private fun parseMods(json: String?): List<SelectedModifier> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(SelectedModifier(0, o.optString("group"), 0, o.optString("option"), o.optLong("price")))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun openOrderLines(orderId: Long): List<CartLine> =
        db.readableDatabase.rawQuery(
            "SELECT product_id, name, price, cost, qty, discount, note, modifiers_json, id, variant_id, variant_name FROM open_order_items WHERE order_id=? ORDER BY id",
            arrayOf(orderId.toString())
        ).use { c ->
            buildList {
                while (c.moveToNext()) {
                    val pid = if (c.isNull(0)) 0L else c.getLong(0)
                    val prod = product(pid) ?: Product(
                        id = pid, name = c.getString(1), categoryId = null, categoryName = null,
                        price = c.getLong(2), cost = c.getLong(3), stock = 0.0, minStock = 0.0,
                        unit = "pcs", barcode = null, active = true, trackStock = false,
                    )
                    val vid = if (c.isNull(9)) null else c.getLong(9)
                    val v = if (vid != null) variant(vid) else null
                    add(CartLine(prod, c.getDouble(4), lineId = c.getLong(8),
                        modifiers = parseMods(if (c.isNull(7)) null else c.getString(7)),
                        discount = c.getLong(5), note = if (c.isNull(6)) "" else c.getString(6),
                        variantId = vid, variantName = v?.name ?: if (c.isNull(10)) null else c.getString(10),
                        variantPrice = v?.price, variantCost = v?.cost))
                }
            }
        }

    fun openOrders(): List<OpenOrder> {
        val rows = mutableListOf<OpenOrder>()
        db.readableDatabase.rawQuery(
            """SELECT o.id, o.code, o.order_type, o.customer_id, c.name, o.table_no, o.note, o.status,
                      o.created_at, o.updated_at,
                      IFNULL((SELECT SUM(qty) FROM open_order_items i WHERE i.order_id=o.id),0),
                      IFNULL((SELECT SUM((price*qty)-discount) FROM open_order_items i WHERE i.order_id=o.id),0)
               FROM open_orders o LEFT JOIN customers c ON c.id=o.customer_id
               WHERE o.status='OPEN' ORDER BY o.updated_at DESC""", null
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                rows.add(OpenOrder(
                    id = id, code = c.getString(1), orderType = c.getString(2),
                    customerId = if (c.isNull(3)) null else c.getLong(3),
                    customerName = if (c.isNull(4)) null else c.getString(4),
                    tableNo = if (c.isNull(5)) null else c.getString(5),
                    note = if (c.isNull(6)) null else c.getString(6),
                    status = c.getString(7), createdAt = c.getLong(8), updatedAt = c.getLong(9),
                    itemCount = c.getDouble(10), total = c.getLong(11),
                    lines = openOrderLines(id),
                ))
            }
        }
        return rows
    }

    fun saveOpenOrder(
        existingId: Long?, lines: List<CartLine>, orderType: String,
        customerId: Long?, tableNo: String, note: String, cashier: String,
    ): Long? {
        if (lines.isEmpty()) return null
        val now = System.currentTimeMillis()
        val dbw = db.writableDatabase
        dbw.beginTransaction()
        try {
            val id = if (existingId != null && existingId > 0) {
                dbw.execSQL(
                    "UPDATE open_orders SET order_type=?, customer_id=?, table_no=?, note=?, updated_at=? WHERE id=?",
                    arrayOf(orderType, customerId, tableNo.takeIf { it.isNotBlank() }, note.takeIf { it.isNotBlank() }, now, existingId)
                )
                dbw.execSQL("DELETE FROM open_order_items WHERE order_id=?", arrayOf(existingId))
                existingId
            } else {
                val next = scalarLong("SELECT IFNULL(MAX(id),0)+1 FROM open_orders", emptyArray()).toInt()
                val code = "OB-" + next.toString().padStart(4, '0')
                dbw.insert("open_orders", null, ContentValues().apply {
                    put("code", code); put("order_type", orderType); put("customer_id", customerId)
                    put("table_no", tableNo.takeIf { it.isNotBlank() }); put("note", note.takeIf { it.isNotBlank() })
                    put("status", "OPEN"); put("created_at", now); put("updated_at", now); put("created_by", cashier)
                })
            }
            lines.forEach { line ->
                val unit = (line.variantPrice ?: unitPrice(line.product, orderType)) + line.modifiers.sumOf { it.price }
                dbw.execSQL(
                    "INSERT INTO open_order_items(order_id, product_id, name, price, cost, qty, discount, note, modifiers_json, variant_id, variant_name) VALUES(?,?,?,?,?,?,?,?,?,?,?)",
                    arrayOf(id, line.product.id, line.product.name, unit, line.variantCost ?: line.product.cost, line.qty,
                        line.discount.coerceAtLeast(0), line.note.takeIf { it.isNotBlank() }, modifiersJson(line.modifiers), line.variantId, line.variantName)
                )
            }
            dbw.setTransactionSuccessful()
            return id
        } finally { dbw.endTransaction() }
    }

    fun deleteOpenOrder(id: Long) {
        db.writableDatabase.execSQL("DELETE FROM open_orders WHERE id=?", arrayOf(id))
    }

    // --------------------------------------------------------------- expenses
    private fun cursorToExpense(c: Cursor) = Expense(
        c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4),
        c.getString(5), if (c.isNull(6)) null else c.getString(6),
        c.getInt(7) == 1, if (c.isNull(8)) null else c.getLong(8), c.getLong(9),
    )

    fun expenses(limit: Int = 150): List<Expense> = db.readableDatabase.rawQuery(
        "SELECT id, code, category, description, amount, method, note, deduct_shift, shift_id, created_at FROM expenses ORDER BY created_at DESC LIMIT ?",
        arrayOf(limit.toString())
    ).use { c -> buildList { while (c.moveToNext()) add(cursorToExpense(c)) } }

    fun addExpense(category: String, description: String, amount: Long, method: String, note: String, deductShift: Boolean): Long {
        if (amount <= 0) return -1
        val day = System.currentTimeMillis().asDayKey().replace("-", "").substring(2)
        var counter = (db.meta("exp_day") ?: "").let { if (it == day) (db.meta("exp_counter") ?: "0").toIntOrNull() ?: 0 else 0 }
        counter++
        db.setMeta("exp_day", day); db.setMeta("exp_counter", counter.toString())
        val code = "EXP-" + counter.toString().padStart(4, '0')
        val shift = activeShift()
        val effectiveDeduct = deductShift && shift != null && method == "CASH"
        val now = System.currentTimeMillis()
        return db.writableDatabase.insert("expenses", null, ContentValues().apply {
            put("code", code); put("category", category.ifBlank { "Lainnya" })
            put("description", description.trim()); put("amount", amount); put("method", method)
            put("note", note.takeIf { it.isNotBlank() })
            put("deduct_shift", if (effectiveDeduct) 1 else 0)
            put("shift_id", if (effectiveDeduct) shift?.id else null)
            put("created_at", now)
        })
    }

    // ----------------------------------------------------------- reservations
    private fun cursorToReservation(c: Cursor) = Reservation(
        c.getLong(0), c.getString(1), if (c.isNull(2)) null else c.getString(2), c.getLong(3),
        c.getInt(4), if (c.isNull(5)) null else c.getString(5), if (c.isNull(6)) null else c.getString(6),
        c.getString(7), c.getLong(8), c.getLong(9),
    )

    fun reservations(): List<Reservation> = db.readableDatabase.rawQuery(
        "SELECT id, name, phone, at_time, guests, table_no, note, status, created_at, updated_at FROM reservations ORDER BY at_time ASC", null
    ).use { c -> buildList { while (c.moveToNext()) add(cursorToReservation(c)) } }

    fun saveReservation(
        id: Long, name: String, phone: String, atTime: Long, guests: Int, tableNo: String, note: String,
    ): Long {
        val now = System.currentTimeMillis()
        val cv = ContentValues().apply {
            put("name", name.trim()); put("phone", phone.trim().takeIf { it.isNotBlank() })
            put("at_time", atTime); put("guests", guests); put("table_no", tableNo.trim().takeIf { it.isNotBlank() })
            put("note", note.trim().takeIf { it.isNotBlank() })
        }
        return if (id == 0L) {
            cv.put("status", "PENDING"); cv.put("created_at", now); cv.put("updated_at", now)
            db.writableDatabase.insert("reservations", null, cv)
        } else {
            cv.put("updated_at", now)
            db.writableDatabase.update("reservations", cv, "id=?", arrayOf(id.toString()))
            id
        }
    }

    fun setReservationStatus(id: Long, status: String) {
        db.writableDatabase.execSQL("UPDATE reservations SET status=?, updated_at=? WHERE id=?",
            arrayOf(status, System.currentTimeMillis(), id))
    }

    // ------------------------------------------------------ laporan lanjutan
    fun profitLoss(from: Long, to: Long): ProfitLossReport {
        var gross = 0L; var discount = 0L; var tax = 0L; var total = 0L
        db.readableDatabase.rawQuery(
            "SELECT IFNULL(SUM(subtotal),0), IFNULL(SUM(discount),0), IFNULL(SUM(tax),0), IFNULL(SUM(total),0) FROM transactions WHERE created_at BETWEEN ? AND ? AND status IN ('PAID','REFUND')",
            arrayOf(from.toString(), to.toString())
        ).use { c ->
            if (c.moveToFirst()) { gross = c.getLong(0); discount = c.getLong(1); tax = c.getLong(2); total = c.getLong(3) }
        }
        val cogs = scalarLong(
            "SELECT IFNULL(SUM(ti.cost*ti.qty),0) FROM transaction_items ti JOIN transactions t ON t.id=ti.transaction_id WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND')",
            arrayOf(from.toString(), to.toString())
        )
        val expenses = scalarLong("SELECT IFNULL(SUM(amount),0) FROM expenses WHERE created_at BETWEEN ? AND ?", arrayOf(from.toString(), to.toString()))
        val txCount = scalarLong("SELECT COUNT(*) FROM transactions WHERE created_at BETWEEN ? AND ? AND status='PAID'", arrayOf(from.toString(), to.toString())).toInt()
        val net = gross - discount
        val gp = net - cogs
        return ProfitLossReport(gross, discount, tax, net, cogs, gp, expenses, gp - expenses, txCount)
    }

    fun cashFlow(from: Long, to: Long): CashFlowReport {
        val cashSales = scalarLong(
            "SELECT IFNULL(SUM(total),0) FROM transactions WHERE created_at BETWEEN ? AND ? AND method='CASH' AND status IN ('PAID','REFUND')",
            arrayOf(from.toString(), to.toString())
        )
        val debtPay = scalarLong("SELECT IFNULL(SUM(amount),0) FROM debt_payments WHERE created_at BETWEEN ? AND ?", arrayOf(from.toString(), to.toString()))
        val expCash = scalarLong("SELECT IFNULL(SUM(amount),0) FROM expenses WHERE created_at BETWEEN ? AND ? AND method='CASH'", arrayOf(from.toString(), to.toString()))
        val tin = cashSales + debtPay
        return CashFlowReport(cashSales, debtPay, tin, expCash, expCash, tin - expCash)
    }

    fun taxSummary(from: Long, to: Long): TaxSummary {
        val taxable = scalarLong(
            "SELECT IFNULL(SUM(total-tax),0) FROM transactions WHERE created_at BETWEEN ? AND ? AND status IN ('PAID','REFUND')",
            arrayOf(from.toString(), to.toString())
        )
        val tax = scalarLong(
            "SELECT IFNULL(SUM(tax),0) FROM transactions WHERE created_at BETWEEN ? AND ? AND status IN ('PAID','REFUND')",
            arrayOf(from.toString(), to.toString())
        )
        val count = scalarLong(
            "SELECT COUNT(*) FROM transactions WHERE created_at BETWEEN ? AND ? AND tax>0 AND status='PAID'",
            arrayOf(from.toString(), to.toString())
        ).toInt()
        return TaxSummary(taxable, tax, count)
    }

    fun orderTypeRows(from: Long, to: Long): List<OrderTypeRow> = db.readableDatabase.rawQuery(
        "SELECT order_type, COUNT(*), IFNULL(SUM(total),0) FROM transactions WHERE created_at BETWEEN ? AND ? AND status='PAID' GROUP BY order_type ORDER BY 3 DESC",
        arrayOf(from.toString(), to.toString())
    ).use { c -> buildList { while (c.moveToNext()) add(OrderTypeRow(c.getString(0), c.getInt(1), c.getLong(2))) } }

    fun modifierRows(from: Long, to: Long): List<ModifierRow> {
        data class Agg(var qty: Double = 0.0, var revenue: Long = 0L, val txs: MutableSet<Long> = mutableSetOf())
        val map = LinkedHashMap<String, Agg>()
        val meta = mutableMapOf<String, Pair<String, String>>()
        db.readableDatabase.rawQuery(
            "SELECT ti.transaction_id, ti.qty, ti.modifiers_json FROM transaction_items ti JOIN transactions t ON t.id=ti.transaction_id WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND') AND ti.modifiers_json IS NOT NULL AND ti.modifiers_json<>''",
            arrayOf(from.toString(), to.toString())
        ).use { c ->
            while (c.moveToNext()) {
                val txnId = c.getLong(0); val qty = c.getDouble(1); val json = c.getString(2)
                runCatching {
                    val arr = JSONArray(json)
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val group = o.optString("group"); val opt = o.optString("option")
                        val key = group + "|" + opt
                        val price = o.optLong("price")
                        meta[key] = group to opt
                        val agg = map.getOrPut(key) { Agg() }
                        agg.qty += qty; agg.revenue += price * qty.toLong(); agg.txs.add(txnId)
                    }
                }
            }
        }
        return map.map { (k, a) -> ModifierRow(meta[k]?.first ?: "", meta[k]?.second ?: "", a.qty, a.revenue, a.txs.size) }
            .sortedByDescending { it.revenue }
    }

    fun bestWorst(from: Long, to: Long): BestWorstReport {
        val rep = report(from, to)
        val best = rep.byDay.filter { it.count > 0 }.maxByOrNull { it.total }
        val worst = rep.byDay.filter { it.count > 0 }.minByOrNull { it.total }
        val worstProducts = db.readableDatabase.rawQuery(
            """SELECT ti.name, SUM(ti.qty), IFNULL(SUM(ti.subtotal-ti.discount),0)
               FROM transaction_items ti JOIN transactions t ON t.id=ti.transaction_id
               WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND')
               GROUP BY ti.name ORDER BY 2 ASC LIMIT 5""",
            arrayOf(from.toString(), to.toString())
        ).use { c -> buildList { while (c.moveToNext()) add(NamedAmount(c.getString(0), c.getLong(2), c.getDouble(1))) } }
        val unsold = scalarLong(
            """SELECT COUNT(*) FROM products p WHERE p.active=1 AND p.id NOT IN (
                 SELECT IFNULL(ti.product_id,0) FROM transaction_items ti JOIN transactions t ON t.id=ti.transaction_id
                 WHERE t.created_at BETWEEN ? AND ? AND t.status IN ('PAID','REFUND')
               )""",
            arrayOf(from.toString(), to.toString())
        ).toInt()
        return BestWorstReport(best, worst, rep.topProducts.take(5), worstProducts, unsold)
    }

    // -------------------------------------------------------------- preorder
    private fun nextPreorderCode(): String {
        val day = System.currentTimeMillis().asDayKey()
        val oldDay = db.meta("pre_day") ?: ""
        var counter = (db.meta("pre_counter") ?: "0").toIntOrNull() ?: 0
        if (oldDay != day) counter = 0
        counter++
        db.setMeta("pre_day", day)
        db.setMeta("pre_counter", counter.toString())
        return "PO-${day.replace("-", "").substring(2)}-${counter.toString().padStart(3, '0')}"
    }

    fun preorders(): List<Preorder> = db.readableDatabase.rawQuery(
        "SELECT id, code, customer_name, phone, pickup_at, note, order_type, items_json, total, status, created_at FROM preorders ORDER BY CASE status WHEN 'NEW' THEN 0 WHEN 'READY' THEN 0 ELSE 1 END, pickup_at ASC, id DESC",
        null
    ).use { c -> buildList { while (c.moveToNext()) add(Preorder(c.getLong(0), c.getString(1), c.getString(2), if (c.isNull(3)) null else c.getString(3), if (c.isNull(4)) null else c.getLong(4), if (c.isNull(5)) null else c.getString(5), c.getString(6), c.getString(7), c.getLong(8), c.getString(9), c.getLong(10))) } }

    fun createPreorder(cart: List<CartLine>, orderType: String, customerName: String, phone: String, pickupAt: Long?, note: String, total: Long): Preorder? {
        if (cart.isEmpty()) return null
        val arr = JSONArray()
        cart.forEach { line ->
            val mods = JSONArray()
            line.modifiers.forEach { m ->
                mods.put(JSONObject().apply {
                    put("group_id", m.groupId); put("group", m.groupName)
                    put("option_id", m.optionId); put("option", m.optionName); put("price", m.price)
                })
            }
            arr.put(JSONObject().apply {
                put("product_id", line.product.id); put("qty", line.qty)
                put("discount", line.discount); put("note", line.note)
                put("variant_id", line.variantId); put("variant_name", line.variantName)
                put("modifiers", mods)
            })
        }
        val now = System.currentTimeMillis()
        val code = nextPreorderCode()
        val id = db.writableDatabase.insert("preorders", null, ContentValues().apply {
            put("code", code); put("customer_name", customerName.trim()); put("phone", phone.takeIf { it.isNotBlank() })
            put("pickup_at", pickupAt); put("note", note.takeIf { it.isNotBlank() }); put("order_type", orderType)
            put("items_json", arr.toString()); put("total", total); put("status", "NEW"); put("created_at", now)
        })
        if (id <= 0) return null
        return Preorder(id, code, customerName.trim(), phone.takeIf { it.isNotBlank() }, pickupAt, note.takeIf { it.isNotBlank() }, orderType, arr.toString(), total, "NEW", now)
    }

    fun preorderCart(p: Preorder): List<CartLine> {
        val out = mutableListOf<CartLine>()
        runCatching {
            val arr = JSONArray(p.itemsJson)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val prod = product(o.getLong("product_id")) ?: continue
                val mods = mutableListOf<SelectedModifier>()
                val ma = o.optJSONArray("modifiers")
                if (ma != null) for (j in 0 until ma.length()) {
                    val mo = ma.getJSONObject(j)
                    mods.add(SelectedModifier(mo.optLong("group_id"), mo.optString("group"), mo.optLong("option_id"), mo.optString("option"), mo.optLong("price")))
                }
                val vid = if (o.isNull("variant_id")) null else o.optLong("variant_id")
                val v = if (vid != null) variant(vid) else null
                out.add(CartLine(prod, o.optDouble("qty", 1.0).coerceAtLeast(0.01), System.currentTimeMillis() + i, mods, o.optLong("discount"), o.optString("note"),
                    variantId = vid, variantName = v?.name ?: if (o.isNull("variant_name")) null else o.optString("variant_name"),
                    variantPrice = v?.price, variantCost = v?.cost))
            }
        }
        return out
    }

    fun updatePreorderStatus(id: Long, status: String) {
        db.writableDatabase.execSQL("UPDATE preorders SET status=? WHERE id=?", arrayOf(status, id))
    }

    // ------------------------------------------------------------- purchases
    private fun nextPurchaseCode(): String {
        val day = System.currentTimeMillis().asDayKey()
        val oldDay = db.meta("pur_day") ?: ""
        var counter = (db.meta("pur_counter") ?: "0").toIntOrNull() ?: 0
        if (oldDay != day) counter = 0
        counter++
        db.setMeta("pur_day", day); db.setMeta("pur_counter", counter.toString())
        return "PB-${day.replace("-", "").substring(2)}-${counter.toString().padStart(3, '0')}"
    }

    fun purchases(limit: Int = 100): List<Purchase> = db.readableDatabase.rawQuery(
        "SELECT id, code, supplier, note, total, created_at FROM purchases ORDER BY created_at DESC LIMIT ?",
        arrayOf(limit.toString())
    ).use { c -> buildList { while (c.moveToNext()) add(Purchase(c.getLong(0), c.getString(1), if (c.isNull(2)) null else c.getString(2), if (c.isNull(3)) null else c.getString(3), c.getLong(4), c.getLong(5))) } }

    fun purchaseItems(purchaseId: Long): List<PurchaseItem> = db.readableDatabase.rawQuery(
        "SELECT id, purchase_id, product_id, name, qty, cost, batch_no, expiry_at FROM purchase_items WHERE purchase_id=? ORDER BY id",
        arrayOf(purchaseId.toString())
    ).use { c -> buildList { while (c.moveToNext()) add(PurchaseItem(c.getLong(0), c.getLong(1), if (c.isNull(2)) null else c.getLong(2), c.getString(3), c.getDouble(4), c.getLong(5), if (c.isNull(6)) null else c.getString(6), if (c.isNull(7)) null else c.getLong(7))) } }

    fun createPurchase(supplier: String, note: String, items: List<PurchaseDraftItem>): Purchase? {
        if (items.isEmpty()) return null
        val now = System.currentTimeMillis()
        val code = nextPurchaseCode()
        val dbw = db.writableDatabase
        dbw.beginTransaction()
        try {
            val pid = dbw.insert("purchases", null, ContentValues().apply {
                put("code", code); put("supplier", supplier.trim().takeIf { it.isNotBlank() })
                put("note", note.trim().takeIf { it.isNotBlank() }); put("total", 0); put("created_at", now)
            })
            if (pid <= 0) return null
            var total = 0L
            items.forEach { d ->
                val qty = d.qty
                if (qty <= 0) return@forEach
                val unit = d.cost.coerceAtLeast(0)
                dbw.execSQL(
                    "UPDATE products SET stock=stock+?, cost=CASE WHEN ?>0 THEN ? ELSE cost END, updated_at=? WHERE id=?",
                    arrayOf(qty, unit, unit, now, d.product.id)
                )
                val batchId = dbw.insert("product_batches", null, ContentValues().apply {
                    put("product_id", d.product.id); put("batch_no", d.batchNo.trim().takeIf { it.isNotBlank() })
                    put("expiry_at", d.expiryAt); put("supplier", supplier.trim().takeIf { it.isNotBlank() })
                    put("cost", if (unit > 0) unit else d.product.cost); put("qty", qty); put("created_at", now)
                })
                dbw.execSQL(
                    "INSERT INTO stock_moves(product_id, delta, type, ref_id, note, created_at, batch_id) VALUES(?,?,?,?,?,?,?)",
                    arrayOf(d.product.id, qty, "PURCHASE", pid, "Pembelian $code", now, batchId)
                )
                dbw.insert("purchase_items", null, ContentValues().apply {
                    put("purchase_id", pid); put("product_id", d.product.id); put("name", d.product.name)
                    put("qty", qty); put("cost", unit); put("batch_no", d.batchNo.trim().takeIf { it.isNotBlank() }); put("expiry_at", d.expiryAt)
                })
                total += (unit * qty).roundToLong()
            }
            dbw.execSQL("UPDATE purchases SET total=? WHERE id=?", arrayOf(total, pid))
            dbw.setTransactionSuccessful()
            return Purchase(pid, code, supplier.trim().takeIf { it.isNotBlank() }, note.trim().takeIf { it.isNotBlank() }, total, now)
        } catch (_: Exception) {
            return null
        } finally { dbw.endTransaction() }
    }

    // --------------------------------------------------------------- backup
    private val backupTables = listOf(
        "users", "categories", "products", "customers", "shifts", "transactions",
        "transaction_items", "stock_moves", "debts", "debt_payments", "meta",
        "modifier_groups", "modifier_options", "product_modifiers", "payment_methods",
        "open_orders", "open_order_items", "expenses", "reservations", "product_batches"
    )

    fun exportJson(): String {
        val root = JSONObject()
        root.put("app", "kasku")
        root.put("version", 1)
        root.put("exported_at", System.currentTimeMillis())
        val settings = JSONObject().apply {
            put("store_name", prefs.storeName)
            put("store_address", prefs.storeAddress)
            put("store_phone", prefs.storePhone)
            put("tax_enabled", prefs.taxEnabled)
            put("tax_percent", prefs.taxPercent)
            put("receipt_footer", prefs.receiptFooter)
            put("require_shift", prefs.requireShift)
            put("round_100", prefs.roundTo100)
            put("show_logo", prefs.showLogo); put("show_address", prefs.showAddress)
            put("show_cashier", prefs.showCashier); put("show_discount", prefs.showDiscount)
            put("show_payment", prefs.showPayment); put("show_footer", prefs.showFooter)
            put("paper80", prefs.paper80); put("auto_cut", prefs.autoCut)
        }
        root.put("settings", settings)
        val data = JSONObject()
        backupTables.forEach { table ->
            val arr = JSONArray()
            db.readableDatabase.rawQuery("SELECT * FROM $table", null).use { c ->
                val cols = c.columnNames
                while (c.moveToNext()) {
                    val row = JSONObject()
                    cols.forEachIndexed { i, col ->
                        when (c.getType(i)) {
                            Cursor.FIELD_TYPE_NULL -> row.put(col, JSONObject.NULL)
                            Cursor.FIELD_TYPE_INTEGER -> row.put(col, c.getLong(i))
                            Cursor.FIELD_TYPE_FLOAT -> row.put(col, c.getDouble(i))
                            else -> row.put(col, c.getString(i))
                        }
                    }
                    arr.put(row)
                }
            }
            data.put(table, arr)
        }
        root.put("data", data)
        return root.toString(2)
    }

    fun importJson(text: String): Boolean {
        val root = JSONObject(text)
        if (root.optString("app") != "kasku") return false
        val data = root.optJSONObject("data") ?: return false
        val dbw = db.writableDatabase
        dbw.beginTransaction()
        try {
            backupTables.reversed().forEach { dbw.execSQL("DELETE FROM $it") }
            for (table in backupTables) {
                val arr = data.optJSONArray(table) ?: continue
                for (i in 0 until arr.length()) {
                    val row = arr.getJSONObject(i)
                    val cv = ContentValues()
                    row.keys().forEach { key ->
                        val v = row.get(key)
                        when (v) {
                            is Int -> cv.put(key, v)
                            is Long -> cv.put(key, v)
                            is Double -> cv.put(key, v)
                            is Boolean -> cv.put(key, if (v) 1 else 0)
                            JSONObject.NULL -> cv.putNull(key)
                            else -> cv.put(key, v.toString())
                        }
                    }
                    dbw.insertOrThrow(table, null, cv)
                }
            }
            db.seedDefaults()
            root.optJSONObject("settings")?.let { s ->
                prefs.storeName = s.optString("store_name", prefs.storeName)
                prefs.storeAddress = s.optString("store_address", "")
                prefs.storePhone = s.optString("store_phone", "")
                prefs.taxEnabled = s.optBoolean("tax_enabled", false)
                prefs.taxPercent = s.optInt("tax_percent", 11)
                prefs.receiptFooter = s.optString("receipt_footer", "")
                prefs.requireShift = s.optBoolean("require_shift", true)
                prefs.roundTo100 = s.optBoolean("round_100", false)
                prefs.showLogo = s.optBoolean("show_logo", true)
                prefs.showAddress = s.optBoolean("show_address", true)
                prefs.showCashier = s.optBoolean("show_cashier", true)
                prefs.showDiscount = s.optBoolean("show_discount", true)
                prefs.showPayment = s.optBoolean("show_payment", true)
                prefs.showFooter = s.optBoolean("show_footer", true)
                prefs.paper80 = s.optBoolean("paper80", false)
                prefs.autoCut = s.optBoolean("auto_cut", true)
            }
            dbw.setTransactionSuccessful()
            prefs.logout()
            return true
        } catch (t: Throwable) {
            return false
        } finally { dbw.endTransaction() }
    }


    // -------------------------------------------------------------- import
    data class ImportResult(val inserted: Int, val updated: Int, val errors: List<String>)

    private fun col(header: List<String>, vararg names: String): Int =
        names.firstNotNullOfOrNull { n -> header.indexOf(n.lowercase()) } ?: -1

    private fun rowValue(row: List<String>, idx: Int): String = if (idx >= 0 && idx < row.size) row[idx].trim() else ""

    private fun categoryIdByName(name: String): Long? {
        if (name.isBlank()) return null
        val existing = categories().firstOrNull { it.name.equals(name, ignoreCase = true) }
        if (existing != null) return existing.id
        val id = addCategory(name)
        return if (id > 0) id else categories().firstOrNull { it.name.equals(name, true) }?.id
    }

    fun importProductsCsv(text: String): ImportResult {
        val table = com.zanqy.kasku.util.parseCsv(text)
        if (table.header.isEmpty()) return ImportResult(0, 0, listOf("File kosong atau header tidak ditemukan."))
        val h = table.header
        val iName = col(h, "nama", "name", "produk", "product")
        val iCat = col(h, "kategori", "category")
        val iPrice = col(h, "harga", "hargajual", "price", "sellingprice")
        val iCost = col(h, "modal", "hargabeli", "cost", "purchaseprice")
        val iStock = col(h, "stok", "stock", "qty")
        val iMin = col(h, "minstok", "minstock", "minimum")
        val iUnit = col(h, "satuan", "unit")
        val iBarcode = col(h, "barcode")
        if (iName < 0 || iPrice < 0) return ImportResult(0, 0, listOf("Kolom 'nama' dan 'harga' wajib ada."))
        val errors = mutableListOf<String>()
        var inserted = 0
        var updated = 0
        table.rows.forEachIndexed { index, row ->
            val name = rowValue(row, iName)
            val price = rowValue(row, iPrice).filter { it.isDigit() }.toLongOrNull()
            if (name.isBlank()) { errors.add("Baris ${index + 2}: nama kosong"); return@forEachIndexed }
            if (price == null) { errors.add("Baris ${index + 2}: harga tidak valid"); return@forEachIndexed }
            val catId = categoryIdByName(rowValue(row, iCat))
            val existing = products().firstOrNull { it.name.equals(name, true) }
            val p = Product(
                id = existing?.id ?: 0L, name = name, categoryId = catId,
                categoryName = rowValue(row, iCat).ifBlank { null },
                price = price,
                cost = rowValue(row, iCost).filter { it.isDigit() }.toLongOrNull() ?: 0L,
                stock = rowValue(row, iStock).replace(",", ".").toDoubleOrNull() ?: 0.0,
                minStock = rowValue(row, iMin).replace(",", ".").toDoubleOrNull() ?: 0.0,
                unit = rowValue(row, iUnit).ifBlank { "pcs" },
                barcode = rowValue(row, iBarcode).ifBlank { null },
                active = true,
            )
            saveProduct(p)
            if (existing == null) inserted++ else updated++
        }
        return ImportResult(inserted, updated, errors.take(20))
    }

    fun importCustomersCsv(text: String): ImportResult {
        val table = com.zanqy.kasku.util.parseCsv(text)
        if (table.header.isEmpty()) return ImportResult(0, 0, listOf("File kosong atau header tidak ditemukan."))
        val h = table.header
        val iName = col(h, "nama", "name", "pelanggan", "customer")
        val iPhone = col(h, "telepon", "phone", "hp", "nomor")
        val iNote = col(h, "catatan", "note", "keterangan")
        if (iName < 0) return ImportResult(0, 0, listOf("Kolom 'nama' wajib ada."))
        val errors = mutableListOf<String>()
        var inserted = 0
        var updated = 0
        table.rows.forEachIndexed { index, row ->
            val name = rowValue(row, iName)
            if (name.isBlank()) { errors.add("Baris ${index + 2}: nama kosong"); return@forEachIndexed }
            val phone = rowValue(row, iPhone)
            val existing = customers().firstOrNull {
                (phone.isNotBlank() && it.phone == phone) || it.name.equals(name, true)
            }
            saveCustomer(
                Customer(
                    id = existing?.id ?: 0L, name = name,
                    phone = phone.ifBlank { null },
                    note = rowValue(row, iNote).ifBlank { null },
                )
            )
            if (existing == null) inserted++ else updated++
        }
        return ImportResult(inserted, updated, errors.take(20))
    }


    fun seedDemo() {
        if (products().isNotEmpty()) return
        val makanan = addCategory("Makanan").takeIf { it > 0 } ?: categories().first { it.name == "Makanan" }.id
        val minuman = addCategory("Minuman").takeIf { it > 0 } ?: categories().first { it.name == "Minuman" }.id
        val snack = addCategory("Snack").takeIf { it > 0 } ?: categories().first { it.name == "Snack" }.id
        val items = listOf(
            Triple("Nasi Goreng Kampung", makanan, 18000L to 7000L),
            Triple("Mie Ayam Spesial", makanan, 15000L to 6000L),
            Triple("Ayam Geprek", makanan, 17000L to 7500L),
            Triple("Es Teh Manis", minuman, 5000L to 1200L),
            Triple("Es Kopi Susu", minuman, 18000L to 6500L),
            Triple("Air Mineral", minuman, 4000L to 2000L),
            Triple("Pisang Goreng", snack, 10000L to 3500L),
            Triple("Kentang Goreng", snack, 12000L to 4500L),
        )
        items.forEach { (name, cat, priceCost) ->
            saveProduct(
                Product(
                    id = 0, name = name, categoryId = cat,
                    categoryName = categories().firstOrNull { it.id == cat }?.name,
                    price = priceCost.first, cost = priceCost.second,
                    stock = 40.0, minStock = 8.0, unit = "porsi",
                    barcode = null, active = true,
                    hasModifiers = name in listOf("Nasi Goreng Kampung", "Mie Ayam Spesial", "Ayam Geprek"),
                )
            )
        }
        saveCustomer(Customer(0, "Budi", "081234567890", "langganan"))
        saveCustomer(Customer(0, "Sari", "081298765432", null))
    }

    fun resetAll() {
        val dbw = db.writableDatabase
        dbw.beginTransaction()
        try {
            backupTables.reversed().forEach { dbw.execSQL("DELETE FROM $it") }
            dbw.execSQL("INSERT INTO categories(name, sort, created_at) VALUES('Umum',0,?)", arrayOf(System.currentTimeMillis()))
            dbw.execSQL("INSERT INTO meta(key, value) VALUES('txn_day','')")
            dbw.execSQL("INSERT INTO meta(key, value) VALUES('txn_counter','0')")
            db.seedDefaults()
            dbw.setTransactionSuccessful()
        } finally { dbw.endTransaction() }
        prefs.logout()
        prefs.clearOwner()
    }
}
