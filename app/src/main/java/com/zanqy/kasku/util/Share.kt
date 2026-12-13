package com.zanqy.kasku.util

import android.content.Context
import android.content.Intent
import com.zanqy.kasku.data.StoreSettings
import com.zanqy.kasku.data.Txn
import com.zanqy.kasku.data.TxnLine

fun Context.shareText(text: String, subject: String = "Kasku") {
    val i = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(i, "Bagikan"))
}

private fun String.fit(width: Int): String = if (length >= width) substring(0, width) else this

private fun line(left: String, right: String, width: Int = 32): String {
    val l = left.fit(width)
    val space = (width - l.length - right.length).coerceAtLeast(1)
    return l + " ".repeat(space) + right
}

private fun center(text: String, width: Int = 32): String {
    if (text.length >= width) return text.take(width)
    val pad = (width - text.length) / 2
    return " ".repeat(pad) + text
}

fun buildReceiptText(store: StoreSettings, txn: Txn, lines: List<TxnLine>): String {
    val sb = StringBuilder()
    val w = 32
    sb.appendLine(center(store.storeName.uppercase(), w))
    if (store.address.isNotBlank()) sb.appendLine(center(store.address, w))
    if (store.phone.isNotBlank()) sb.appendLine(center(store.phone, w))
    sb.appendLine("-".repeat(w))
    sb.appendLine("No   : ${txn.code}")
    sb.appendLine("Tgl  : ${txn.createdAt.asDateTime()}")
    sb.appendLine("Kasir: ${txn.cashier}")
    if (!txn.customerName.isNullOrBlank()) sb.appendLine("Plg  : ${txn.customerName}")
    sb.appendLine("Tipe : ${orderTypeLabel(txn.orderType)}")
    sb.appendLine("-".repeat(w))
    lines.forEach { l ->
        sb.appendLine(l.name.fit(w))
        sb.appendLine(line("  ${l.qty.asQty()} x ${l.price.asRupiah()}", l.subtotal.asRupiah(), w))
    }
    sb.appendLine("-".repeat(w))
    sb.appendLine(line("Subtotal", txn.subtotal.asRupiah(), w))
    if (txn.discount > 0) sb.appendLine(line("Diskon", "-" + txn.discount.asRupiah(), w))
    if (txn.tax > 0) sb.appendLine(line("Pajak", txn.tax.asRupiah(), w))
    sb.appendLine(line("TOTAL", txn.total.asRupiah(), w))
    sb.appendLine(line(methodLabel(txn.method), txn.paid.asRupiah(), w))
    if (txn.change > 0) sb.appendLine(line("Kembali", txn.change.asRupiah(), w))
    sb.appendLine("-".repeat(w))
    if (!txn.note.isNullOrBlank()) {
        sb.appendLine("Catatan: ${txn.note}")
        sb.appendLine("-".repeat(w))
    }
    if (store.receiptFooter.isNotBlank()) sb.appendLine(center(store.receiptFooter, w))
    sb.appendLine()
    sb.appendLine(center("KASKU", w))
    return sb.toString()
}
