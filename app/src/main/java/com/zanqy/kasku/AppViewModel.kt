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
import com.zanqy.kasku.data.KaskuRepo
import com.zanqy.kasku.data.Product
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
    data object Transactions : Page
    data object Reports : Page
    data object Customers : Page
    data object Shift : Page
    data object Settings : Page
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
    }

    fun refreshCatalog() {
        products = repo.products()
        categories = repo.categories()
        dashboard = repo.dashboard()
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
        val existing = cart.firstOrNull { it.product.id == p.id }
        cart = if (existing != null) cart.map {
            if (it.product.id == p.id) it.copy(qty = it.qty + 1) else it
        } else cart + CartLine(p, 1.0)
    }

    fun setQty(productId: Long, qty: Double) {
        cart = if (qty <= 0) cart.filterNot { it.product.id == productId }
        else cart.map { if (it.product.id == productId) it.copy(qty = qty) else it }
    }

    fun clearCart() {
        cart = emptyList()
        discountValue = 0L
        discountPercent = false
    }

    fun setDiscount(value: Long, percent: Boolean) {
        discountValue = value.coerceAtLeast(0)
        discountPercent = percent
    }

    fun openReceipt(id: Long) {
        backStack = listOf(Page.Kasir, Page.Receipt(id))
    }

    fun totals(): Totals {
        val subtotal = cart.sumOf { (it.product.price * it.qty).roundToLong() }
        val discount = if (discountPercent) (subtotal * discountValue / 100.0).roundToLong() else discountValue.coerceAtMost(subtotal)
        val base = (subtotal - discount).coerceAtLeast(0)
        val tax = if (settings.taxEnabled) (base * settings.taxPercent / 100.0).roundToLong() else 0L
        var total = base + tax
        if (settings.roundTo100) total = ((total + 99) / 100) * 100
        val items = cart.sumOf { it.qty }
        return Totals(subtotal, discount, tax, total, items)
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
        )
        if (result != null) {
            cart = emptyList()
            discountValue = 0L
            discountPercent = false
            refreshCatalog()
            refreshTransactions()
            refreshCustomers()
            refreshShifts()
            openReceipt(result.txn.id)
        } else {
            emit("Transaksi gagal disimpan.")
        }
        return result
    }

    fun saveProduct(p: Product): Boolean {
        if (p.name.isBlank()) { emit("Nama produk wajib diisi."); return false }
        repo.saveProduct(p)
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

    fun emit(msg: String) { message = msg }
    fun clearMessage() { message = null }
}
