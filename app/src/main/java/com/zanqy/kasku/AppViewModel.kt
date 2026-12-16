package com.zanqy.kasku

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.zanqy.kasku.data.CartLine
import com.zanqy.kasku.data.Category
import com.zanqy.kasku.data.Customer
import com.zanqy.kasku.data.DashboardData
import com.zanqy.kasku.data.Debt
import com.zanqy.kasku.data.Expense
import com.zanqy.kasku.data.KaskuRepo
import com.zanqy.kasku.data.ModifierGroup
import com.zanqy.kasku.data.OpenOrder
import com.zanqy.kasku.data.PaymentMethod
import com.zanqy.kasku.data.Preorder
import com.zanqy.kasku.data.Product
import com.zanqy.kasku.data.ProductVariant
import com.zanqy.kasku.data.Reservation
import com.zanqy.kasku.data.SelectedModifier
import com.zanqy.kasku.data.ReportData
import com.zanqy.kasku.data.Shift
import com.zanqy.kasku.data.StoreSettings
import com.zanqy.kasku.data.Totals
import com.zanqy.kasku.data.Txn
import com.zanqy.kasku.data.TxnWithLines
import com.zanqy.kasku.data.User
import com.zanqy.kasku.util.daysAgoStart
import com.zanqy.kasku.util.endOfDay
import com.zanqy.kasku.util.startOfDay
import kotlin.math.roundToLong

sealed interface Page {
    data object Home : Page
    data object Kasir : Page
    data object Products : Page
    data object Stock : Page
    data object StockAdd : Page
    data object Transactions : Page
    data object Reports : Page
    data object ReportsPro : Page
    data object Customers : Page
    data object Shift : Page
    data object Settings : Page
    data object ReceiptSettings : Page
    data object Payments : Page
    data object Expenses : Page
    data object Reservations : Page
    data object PreorderForm : Page
    data object Preorders : Page
    data class Variants(val productId: Long) : Page
    data object Purchases : Page
    data object PurchaseForm : Page
    data object More : Page
    data object Checkout : Page
    data object ImportData : Page
    data class ProductEditor(val id: Long = 0L) : Page
    data class CustomerEditor(val id: Long = 0L) : Page
    data class TxnDetail(val id: Long) : Page
    data class Receipt(val id: Long) : Page
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val repo = KaskuRepo(app)

    var settings by mutableStateOf(repo.prefs.store()); private set
    var user by mutableStateOf<User?>(null); private set
    var setupDone by mutableStateOf(repo.prefs.hasOwner()); private set

    var backStack by mutableStateOf(listOf<Page>(Page.Home))
    val page: Page get() = backStack.last()

    var products by mutableStateOf<List<Product>>(emptyList()); private set
    var categories by mutableStateOf<List<Category>>(emptyList()); private set
    var customers by mutableStateOf<List<Customer>>(emptyList()); private set
    var dashboard by mutableStateOf<DashboardData?>(null); private set
    var txns by mutableStateOf<List<Txn>>(emptyList()); private set
    var shifts by mutableStateOf<List<Shift>>(emptyList()); private set
    var debts by mutableStateOf<List<Debt>>(emptyList()); private set
    var users by mutableStateOf<List<User>>(emptyList()); private set
    var activeShift by mutableStateOf<Shift?>(null); private set
    var report by mutableStateOf<ReportData?>(null); private set
    var openOrders by mutableStateOf<List<OpenOrder>>(emptyList()); private set
    var paymentMethods by mutableStateOf<List<PaymentMethod>>(emptyList()); private set
    var expenses by mutableStateOf<List<Expense>>(emptyList()); private set
    var reservations by mutableStateOf<List<Reservation>>(emptyList()); private set
    var preorders by mutableStateOf<List<Preorder>>(emptyList()); private set
    var activePreorderId by mutableStateOf<Long?>(null); private set
    var modifierGroups by mutableStateOf<List<ModifierGroup>>(emptyList()); private set
    var openOrderId by mutableStateOf<Long?>(null); private set
    private var lineCounter = System.currentTimeMillis()

    var cart by mutableStateOf<List<CartLine>>(emptyList()); private set
    var orderType by mutableStateOf("DINE_IN"); private set
    var search by mutableStateOf(""); private set
    var selectedCategory by mutableStateOf<Long?>(null); private set
    var cartOpen by mutableStateOf(false)
    var discountValue by mutableStateOf(0L); private set
    var discountPercent by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null)

    init {
        refreshAll()
    }

    fun refreshAll() {
        products = repo.products()
        categories = repo.categories()
        customers = repo.customers()
        dashboard = repo.dashboard()
        txns = repo.transactions(120)
        shifts = repo.shifts()
        debts = repo.debts()
        users = repo.users()
        activeShift = repo.activeShift()
        settings = repo.prefs.store()
        openOrders = repo.openOrders()
        paymentMethods = repo.paymentMethods()
        expenses = repo.expenses()
        reservations = repo.reservations()
        preorders = repo.preorders()
        modifierGroups = repo.allModifierGroups()
    }

    fun refreshCatalog() {
        products = repo.products()
        categories = repo.categories()
        dashboard = repo.dashboard()
        modifierGroups = repo.allModifierGroups()
    }

    fun refreshTransactions() {
        txns = repo.transactions(150)
        dashboard = repo.dashboard()
    }

    fun refreshCustomers() {
        customers = repo.customers()
        debts = repo.debts()
    }

    fun refreshShifts() {
        shifts = repo.shifts()
        activeShift = repo.activeShift()
    }

    fun loadReport(days: Int) {
        val to = endOfDay()
        val from = if (days <= 1) startOfDay() else daysAgoStart(days - 1)
        report = repo.report(from, to)
    }

    fun navigate(p: Page) {
        if (backStack.last() == p) return
        backStack = backStack + p
    }

    fun tab(p: Page) {
        backStack = listOf(p)
    }

    fun back() {
        backStack = if (backStack.size > 1) backStack.dropLast(1) else backStack
    }

    fun setup(storeName: String, ownerName: String, pin: String, address: String, phone: String) {
        repo.setupStore(storeName.trim(), ownerName.trim(), pin, address.trim(), phone.trim())
        setupDone = true
        user = repo.users().firstOrNull()
        settings = repo.prefs.store()
        refreshAll()
        tab(Page.Home)
    }

    fun login(u: User) {
        repo.prefs.login(u.id, u.name, u.role)
        user = u
        settings = repo.prefs.store()
        refreshAll()
        tab(Page.Home)
    }

    fun logout() {
        repo.prefs.logout()
        user = null
        cart = emptyList()
        tab(Page.Home)
    }

    fun applySearch(q: String) { search = q }
    fun setCategory(id: Long?) { selectedCategory = id }
    fun applyOrderType(t: String) { orderType = t }

    fun addToCart(p: Product) {
        addLine(p, 1.0, emptyList(), 0L, "")
    }

    fun addLine(p: Product, qty: Double, modifiers: List<SelectedModifier>, discount: Long = 0L, note: String = "", variant: ProductVariant? = null) {
        lineCounter++
        cart = cart + CartLine(
            p, qty, lineCounter, modifiers, discount.coerceAtLeast(0), note,
            variantId = variant?.id, variantName = variant?.name,
            variantPrice = variant?.price, variantCost = variant?.cost,
        )
    }

    fun setQty(productId: Long, qty: Double) {
        cart = if (qty <= 0) cart.filterNot { it.product.id == productId }
        else cart.map { if (it.product.id == productId) it.copy(qty = qty) else it }
    }

    fun updateLine(lineId: Long, qty: Double, discount: Long, note: String) {
        cart = if (qty <= 0) cart.filterNot { it.lineId == lineId }
        else cart.map {
            if (it.lineId == lineId) {
                val gross = repo.cartLineGross(it, orderType)
                it.copy(qty = qty, discount = discount.coerceIn(0, gross), note = note.trim())
            } else it
        }
    }

    fun removeLine(lineId: Long) {
        cart = cart.filterNot { it.lineId == lineId }
    }

    fun clearCart() {
        cart = emptyList()
        discountValue = 0L
        discountPercent = false
        openOrderId = null
        activePreorderId = null
    }

    fun setDiscount(value: Long, percent: Boolean) {
        discountValue = value.coerceAtLeast(0)
        discountPercent = percent
    }

    fun openReceipt(id: Long) {
        backStack = listOf(Page.Kasir, Page.Receipt(id))
    }

    fun totals(): Totals {
        val subtotal = cart.sumOf { repo.cartLineGross(it, orderType) }
        val itemDiscount = cart.sumOf { it.discount.coerceAtLeast(0) }
        val afterItem = (subtotal - itemDiscount).coerceAtLeast(0)
        val orderDiscount = if (discountPercent) (afterItem * discountValue / 100.0).roundToLong() else discountValue.coerceAtMost(afterItem)
        val discount = itemDiscount + orderDiscount
        val base = (subtotal - discount).coerceAtLeast(0)
        val tax = if (settings.taxEnabled) (base * settings.taxPercent / 100.0).roundToLong() else 0L
        var total = base + tax
        if (settings.roundTo100) total = ((total + 99) / 100) * 100
        val items = cart.sumOf { it.qty }
        return Totals(subtotal, discount, tax, total, items, itemDiscount)
    }

    fun checkout(
        discValue: Long,
        discPercent: Boolean,
        method: String,
        paid: Long,
        customerId: Long?,
        note: String,
    ): TxnWithLines? {
        if (cart.isEmpty()) return null
        if (method == "BON" && customerId == null) {
            emit("Pilih pelanggan dulu untuk bon.")
            return null
        }
        val result = repo.createSale(
            cart = cart,
            discountValue = discValue,
            discountPercent = discPercent,
            method = method,
            paid = paid,
            customerId = customerId,
            orderType = orderType,
            note = note,
            cashier = user?.name ?: "Kasir",
            openOrderId = openOrderId,
        )
        if (result != null) {
            activePreorderId?.let { pid -> repo.updatePreorderStatus(pid, "DONE") }
            activePreorderId = null
            cart = emptyList()
            discountValue = 0L
            discountPercent = false
            openOrderId = null
            refreshCatalog()
            refreshTransactions()
            refreshCustomers()
            refreshShifts()
            openOrders = repo.openOrders()
            preorders = repo.preorders()
            openReceipt(result.txn.id)
        } else {
            emit("Transaksi gagal disimpan.")
        }
        return result
    }

    fun saveProduct(p: Product, modifierGroupIds: List<Long>? = null): Boolean {
        if (p.name.isBlank()) { emit("Nama produk wajib diisi."); return false }
        val savedId = repo.saveProduct(p)
        if (p.hasModifiers && savedId > 0) {
            repo.setProductModifierGroups(savedId, modifierGroupIds ?: repo.allModifierGroups().map { it.id })
        }
        refreshCatalog()
        emit("Produk disimpan.")
        return true
    }

    fun saveCustomer(c: Customer): Boolean {
        if (c.name.isBlank()) { emit("Nama pelanggan wajib diisi."); return false }
        repo.saveCustomer(c)
        refreshCustomers()
        emit("Pelanggan disimpan.")
        return true
    }

    fun openShift(cash: Long, note: String): Boolean {
        if (activeShift != null) { emit("Shift masih terbuka."); return false }
        repo.openShift(cash, user?.name ?: "Kasir", note)
        refreshShifts()
        emit("Shift dibuka.")
        return true
    }

    fun submitPreorder(name: String, phone: String, pickupAt: Long?, note: String): Boolean {
        if (cart.isEmpty()) { emit("Keranjang masih kosong."); return false }
        if (name.isBlank()) { emit("Nama pelanggan wajib diisi."); return false }
        if (pickupAt == null) { emit("Tanggal dan jam ambil wajib diisi."); return false }
        val p = repo.createPreorder(cart, orderType, name, phone, pickupAt, note, totals().total)
        if (p == null) { emit("Pre-order gagal disimpan."); return false }
        clearCart()
        preorders = repo.preorders()
        emit("Pre-order ${p.code} disimpan.")
        return true
    }

    fun loadPreorder(id: Long): Boolean {
        val p = preorders.firstOrNull { it.id == id } ?: repo.preorders().firstOrNull { it.id == id } ?: return false
        if (p.status == "DONE" || p.status == "CANCELLED") { emit("Pre-order ini sudah ditutup."); return false }
        val lines = repo.preorderCart(p)
        if (lines.isEmpty()) { emit("Item pre-order tidak ditemukan."); return false }
        cart = lines
        orderType = p.orderType
        openOrderId = null
        activePreorderId = p.id
        discountValue = 0L; discountPercent = false
        backStack = listOf(Page.Kasir)
        emit("Pre-order ${p.code} dimuat ke kasir.")
        return true
    }

    fun setPreorderStatus(id: Long, status: String) {
        repo.updatePreorderStatus(id, status)
        preorders = repo.preorders()
        emit("Status pre-order diperbarui.")
    }

    fun closeShift(cash: Long, note: String): Boolean {
        val shift = activeShift ?: return false
        repo.closeShift(shift.id, cash, note)
        refreshShifts()
        emit("Shift ditutup.")
        return true
    }

    fun refund(txnId: Long, reason: String): Boolean {
        val ok = repo.refund(txnId, reason)
        if (ok) {
            refreshCatalog()
            refreshTransactions()
            refreshCustomers()
            refreshShifts()
            emit("Transaksi direfund.")
        } else emit("Refund gagal.")
        return ok
    }

    fun adjustStock(productId: Long, newStock: Double, note: String) {
        repo.adjustStock(productId, newStock, note)
        refreshCatalog()
        emit("Stok diperbarui.")
    }

    fun payDebt(debtId: Long, amount: Long) {
        if (amount <= 0) return
        repo.payDebt(debtId, amount)
        refreshCustomers()
        emit("Pembayaran dicatat.")
    }

    fun seedDemo() {
        repo.seedDemo()
        refreshAll()
        emit("Contoh produk dimuat. Silakan ubah atau hapus.")
    }

    fun resetAllData() {
        repo.resetAll()
        setupDone = false
        user = null
        cart = emptyList()
        backStack = listOf(Page.Home)
        refreshAll()
    }

    fun updateSettings(s: StoreSettings) {
        repo.prefs.saveStore(s)
        settings = repo.prefs.store()
        emit("Pengaturan disimpan.")
    }

    fun renameUser(id: Long, name: String) {
        if (name.isBlank()) { emit("Nama tidak boleh kosong."); return }
        repo.updateUserName(id, name)
        users = repo.users()
        if (user?.id == id) {
            user = user?.copy(name = name.trim())
            repo.prefs.sessionName = name.trim()
        }
        emit("Nama diperbarui.")
    }

    fun changePin(id: Long, pin: String) {
        if (pin.length !in 4..6 || !pin.all { it.isDigit() }) { emit("PIN harus 4-6 angka."); return }
        repo.updatePin(id, pin)
        if (user?.id == id) user = user?.copy(pin = pin)
        emit("PIN diperbarui.")
    }

    fun addUser(name: String, pin: String, role: String) {
        if (name.isBlank() || pin.length < 4) { emit("Nama dan PIN minimal 4 digit."); return }
        repo.addUser(name, pin, role)
        users = repo.users()
        emit("Pengguna ditambahkan.")
    }

    // ---------------------------------------------------------- open orders
    fun holdOrder(customerId: Long?, tableNo: String, note: String): Boolean {
        if (cart.isEmpty()) { emit("Keranjang masih kosong."); return false }
        val id = repo.saveOpenOrder(openOrderId, cart, orderType, customerId, tableNo, note, user?.name ?: "Kasir")
        if (id == null) { emit("Gagal menyimpan pesanan."); return false }
        cart = emptyList()
        discountValue = 0L
        discountPercent = false
        openOrderId = null
        openOrders = repo.openOrders()
        emit("Pesanan disimpan sebagai open bill.")
        return true
    }

    fun loadOpenOrder(id: Long): Boolean {
        val order = repo.openOrders().firstOrNull { it.id == id } ?: return false
        cart = order.lines.mapIndexed { index, line ->
            lineCounter++
            line.copy(lineId = lineCounter)
        }
        orderType = order.orderType
        openOrderId = order.id
        openOrders = repo.openOrders()
        return true
    }

    fun cancelOpenOrder(id: Long) {
        repo.deleteOpenOrder(id)
        openOrders = repo.openOrders()
        if (openOrderId == id) openOrderId = null
        emit("Pesanan dibatalkan.")
    }

    // ------------------------------------------------------- payment methods
    fun addPaymentMethod(name: String) {
        if (name.isBlank()) return
        repo.addPaymentMethod(name)
        paymentMethods = repo.paymentMethods()
        emit("Metode pembayaran ditambahkan.")
    }

    fun togglePaymentMethod(id: Long, active: Boolean) {
        repo.setPaymentMethodActive(id, active)
        paymentMethods = repo.paymentMethods()
    }

    // ------------------------------------------------------------- expenses
    fun addExpense(category: String, description: String, amount: Long, method: String, note: String, deductShift: Boolean): Boolean {
        if (amount <= 0) { emit("Nominal pengeluaran harus lebih dari 0."); return false }
        if (description.isBlank()) { emit("Keterangan wajib diisi."); return false }
        val id = repo.addExpense(category, description, amount, method, note, deductShift)
        if (id < 0) { emit("Gagal menyimpan pengeluaran."); return false }
        expenses = repo.expenses()
        refreshShifts()
        dashboard = repo.dashboard()
        emit("Pengeluaran disimpan.")
        return true
    }

    // ---------------------------------------------------------- reservations
    fun saveReservation(id: Long, name: String, phone: String, atTime: Long, guests: Int, tableNo: String, note: String): Boolean {
        if (name.isBlank()) { emit("Nama pelanggan wajib diisi."); return false }
        repo.saveReservation(id, name, phone, atTime, guests, tableNo, note)
        reservations = repo.reservations()
        emit(if (id == 0L) "Reservasi dibuat." else "Reservasi diperbarui.")
        return true
    }

    fun setReservationStatus(id: Long, status: String) {
        repo.setReservationStatus(id, status)
        reservations = repo.reservations()
    }

    fun addStock(productId: Long, qty: Double, cost: Long, batchNo: String, expiryAt: Long?, supplier: String, note: String): Boolean {
        if (qty <= 0) { emit("Jumlah stok harus lebih dari 0."); return false }
        val ok = repo.addStock(productId, qty, cost, batchNo, expiryAt, supplier, note)
        if (ok) { refreshCatalog(); emit("Stok ditambahkan.") } else emit("Gagal menambah stok.")
        return ok
    }

    fun modifiersFor(productId: Long): List<ModifierGroup> = repo.modifierGroupsForProduct(productId)

    fun unitPrice(p: Product): Long = repo.unitPrice(p, orderType)

    fun emit(msg: String) { message = msg }
    fun clearMessage() { message = null }
}
