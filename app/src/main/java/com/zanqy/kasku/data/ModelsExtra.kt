package com.zanqy.kasku.data

data class SelectedModifier(
    val groupId: Long,
    val groupName: String,
    val optionId: Long,
    val optionName: String,
    val price: Long,
)

data class ModifierOption(
    val id: Long,
    val groupId: Long,
    val name: String,
    val price: Long,
    val cost: Long = 0L,
)

data class ModifierGroup(
    val id: Long,
    val name: String,
    val required: Boolean,
    val multi: Boolean,
    val minSelect: Int,
    val maxSelect: Int,
    val options: List<ModifierOption>,
)

data class PaymentMethod(
    val id: Long,
    val code: String,
    val name: String,
    val kind: String,
    val active: Boolean,
    val isDefault: Boolean,
    val sort: Int,
)

data class OpenOrder(
    val id: Long,
    val code: String,
    val orderType: String,
    val customerId: Long?,
    val customerName: String?,
    val tableNo: String?,
    val note: String?,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
    val itemCount: Double,
    val total: Long,
    val lines: List<CartLine> = emptyList(),
)

data class Expense(
    val id: Long,
    val code: String,
    val category: String,
    val description: String,
    val amount: Long,
    val method: String,
    val note: String?,
    val deductShift: Boolean,
    val shiftId: Long?,
    val createdAt: Long,
)

data class Reservation(
    val id: Long,
    val name: String,
    val phone: String?,
    val atTime: Long,
    val guests: Int,
    val tableNo: String?,
    val note: String?,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
)

data class ProductBatch(
    val id: Long,
    val productId: Long,
    val batchNo: String?,
    val expiryAt: Long?,
    val supplier: String?,
    val cost: Long,
    val qty: Double,
    val createdAt: Long,
)

data class ProfitLossReport(
    val grossSales: Long, val discount: Long, val tax: Long, val netSales: Long,
    val cogs: Long, val grossProfit: Long, val expenses: Long, val netProfit: Long,
    val txCount: Int,
)

data class CashFlowReport(
    val cashSales: Long, val debtPayments: Long, val totalIn: Long,
    val expensesCash: Long, val totalOut: Long, val net: Long,
)

data class TaxSummary(val taxable: Long, val tax: Long, val txCount: Int)

data class OrderTypeRow(val code: String, val count: Int, val total: Long)

data class ModifierRow(val group: String, val option: String, val qty: Double, val revenue: Long, val txCount: Int)

data class BestWorstReport(
    val bestDay: DayPoint?, val worstDay: DayPoint?,
    val topProducts: List<NamedAmount>, val worstProducts: List<NamedAmount>, val unsoldCount: Int,
)

data class Preorder(
    val id: Long,
    val code: String,
    val customerName: String,
    val phone: String?,
    val pickupAt: Long?,
    val note: String?,
    val orderType: String,
    val itemsJson: String,
    val total: Long,
    val status: String,
    val createdAt: Long,
)

data class ProductVariant(
    val id: Long,
    val productId: Long,
    val name: String,
    val price: Long,
    val cost: Long,
    val stock: Double,
    val active: Boolean = true,
    val createdAt: Long = 0L,
)

data class Purchase(
    val id: Long,
    val code: String,
    val supplier: String?,
    val note: String?,
    val total: Long,
    val createdAt: Long,
)

data class PurchaseItem(
    val id: Long,
    val purchaseId: Long,
    val productId: Long?,
    val name: String,
    val qty: Double,
    val cost: Long,
    val batchNo: String?,
    val expiryAt: Long?,
)

data class PurchaseDraftItem(
    val product: Product,
    val qty: Double,
    val cost: Long,
    val batchNo: String,
    val expiryAt: Long?,
)
