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
