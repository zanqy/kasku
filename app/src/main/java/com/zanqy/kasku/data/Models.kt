package com.zanqy.kasku.data

data class User(
    val id: Long,
    val name: String,
    val pin: String,
    val role: String,
    val active: Boolean,
)

data class Category(
    val id: Long,
    val name: String,
    val sort: Int,
    val productCount: Int = 0,
)

data class Product(
    val id: Long,
    val name: String,
    val categoryId: Long?,
    val categoryName: String?,
    val price: Long,
    val cost: Long,
    val stock: Double,
    val minStock: Double,
    val unit: String,
    val barcode: String?,
    val active: Boolean,
    val priceTakeaway: Long? = null,
    val priceDelivery: Long? = null,
    val trackStock: Boolean = true,
    val allowDecimal: Boolean = false,
    val hasModifiers: Boolean = false,
    val hasVariants: Boolean = false,
)

data class Customer(
    val id: Long,
    val name: String,
    val phone: String?,
    val note: String?,
    val totalSpend: Long = 0,
    val debt: Long = 0,
)

data class CartLine(
    val product: Product,
    val qty: Double,
    val lineId: Long = 0L,
    val modifiers: List<SelectedModifier> = emptyList(),
    val discount: Long = 0L,
    val note: String = "",
    val variantId: Long? = null,
    val variantName: String? = null,
    val variantPrice: Long? = null,
    val variantCost: Long? = null,
)

data class Totals(
    val subtotal: Long,
    val discount: Long,
    val tax: Long,
    val total: Long,
    val itemCount: Double,
    val itemDiscount: Long = 0L,
)

data class Shift(
    val id: Long,
    val openedAt: Long,
    val closedAt: Long?,
    val openingCash: Long,
    val closingCash: Long?,
    val expectedCash: Long?,
    val variance: Long?,
    val status: String,
    val openedBy: String,
    val note: String?,
)

data class Txn(
    val id: Long,
    val code: String,
    val createdAt: Long,
    val shiftId: Long?,
    val cashier: String,
    val customerId: Long?,
    val customerName: String?,
    val subtotal: Long,
    val discount: Long,
    val tax: Long,
    val total: Long,
    val paid: Long,
    val change: Long,
    val method: String,
    val orderType: String,
    val note: String?,
    val status: String,
)

data class TxnLine(
    val id: Long,
    val transactionId: Long,
    val productId: Long?,
    val name: String,
    val price: Long,
    val cost: Long,
    val qty: Double,
    val subtotal: Long,
    val note: String? = null,
    val discount: Long = 0L,
    val modifiersJson: String? = null,
    val variantId: Long? = null,
    val variantName: String? = null,
)

data class TxnWithLines(
    val txn: Txn,
    val lines: List<TxnLine>,
)

data class StockMove(
    val id: Long,
    val productId: Long,
    val delta: Double,
    val type: String,
    val refId: Long?,
    val note: String?,
    val createdAt: Long,
    val batchId: Long? = null,
)

data class DayPoint(val day: String, val total: Long, val count: Int)

data class NamedAmount(val name: String, val amount: Long, val qty: Double = 0.0)

data class DashboardData(
    val todayTotal: Long,
    val todayCount: Int,
    val todayItems: Double,
    val monthTotal: Long,
    val lowStock: List<Product>,
    val recent: List<Txn>,
    val topToday: List<NamedAmount>,
)

data class ReportData(
    val from: Long,
    val to: Long,
    val total: Long,
    val count: Int,
    val items: Double,
    val profit: Long,
    val average: Long,
    val byDay: List<DayPoint>,
    val topProducts: List<NamedAmount>,
    val byCategory: List<NamedAmount>,
    val byMethod: List<NamedAmount>,
)

data class Debt(
    val id: Long,
    val customerId: Long,
    val customerName: String,
    val transactionId: Long?,
    val amount: Long,
    val paid: Long,
    val createdAt: Long,
    val dueAt: Long?,
    val status: String,
) {
    val remaining: Long get() = amount - paid
}

data class StoreSettings(
    val storeName: String = "Kasku",
    val address: String = "",
    val phone: String = "",
    val taxEnabled: Boolean = false,
    val taxPercent: Int = 11,
    val receiptFooter: String = "Terima kasih sudah mampir.",
    val requireShift: Boolean = true,
    val roundTo100: Boolean = false,
    val cashierName: String = "",
    val showLogo: Boolean = true,
    val showAddress: Boolean = true,
    val showCashier: Boolean = true,
    val showDiscount: Boolean = true,
    val showPayment: Boolean = true,
    val showFooter: Boolean = true,
    val paper80: Boolean = false,
    val autoCut: Boolean = true,
)
