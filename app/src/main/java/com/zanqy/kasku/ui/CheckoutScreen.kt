package com.zanqy.kasku.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.Page
import com.zanqy.kasku.data.PaymentMethod
import com.zanqy.kasku.data.TxnWithLines
import com.zanqy.kasku.util.asDateTime
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah
import com.zanqy.kasku.util.buildReceiptText
import com.zanqy.kasku.util.methodLabel
import com.zanqy.kasku.util.orderTypeLabel
import com.zanqy.kasku.util.shareText
import org.json.JSONArray

@Composable
fun CheckoutScreen(vm: AppViewModel, wide: Boolean) {
    val p = Kasku.palette
    val totals = vm.totals()
    val context = LocalContext.current
    val methods = vm.paymentMethods
    var method by remember { mutableStateOf(methods.firstOrNull { it.kind == "CASH" }?.code ?: methods.firstOrNull()?.code ?: "CASH") }
    var paidText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var customerId by remember { mutableStateOf<Long?>(null) }
    var showCustomer by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val paid = paidText.toLongOrNull() ?: 0L
    val methodKind = methods.firstOrNull { it.code == method }?.kind ?: if (method == "BON") "BON" else "CASH"
    val isCash = methodKind == "CASH"
    val isBon = methodKind == "BON"
    val effectivePaid = if (isCash || isBon) paid else totals.total
    val change = (effectivePaid - totals.total).coerceAtLeast(0)
    val remaining = (totals.total - effectivePaid).coerceAtLeast(0)
    val customer = vm.customers.firstOrNull { it.id == customerId }

    if (vm.cart.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                EmptyState("Keranjang sudah kosong.", "Kembali ke kasir untuk memilih produk.", icon = Icons.Outlined.ReceiptLong)
                KaskuButton("Ke kasir", { vm.tab(Page.Kasir) })
            }
        }
        return
    }

    fun setMethod(m: String) {
        method = m
        val kind = methods.firstOrNull { it.code == m }?.kind ?: if (m == "BON") "BON" else "CASH"
        paidText = if (kind == "CASH" || kind == "BON") "" else totals.total.toString()
        error = null
    }

    fun confirm() {
        val kind = methods.firstOrNull { it.code == method }?.kind ?: if (method == "BON") "BON" else "CASH"
        if (kind == "BON" && customerId == null) { error = "Bon butuh pelanggan. Pilih dulu."; return }
        if (kind != "BON" && effectivePaid < totals.total) { error = "Uang diterima masih kurang."; return }
        val res = vm.checkout(
            discValue = vm.discountValue,
            discPercent = vm.discountPercent,
            method = method,
            paid = effectivePaid,
            customerId = customerId,
            note = note,
        )
        if (res == null && vm.message == null) error = "Pembayaran gagal."
    }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = if (wide) 30.dp else 16.dp)) {
        TopBar(
            "Pembayaran", subtitle = "${vm.cart.size} jenis · ${totals.itemCount.asQty()} item",
            onBack = { vm.back() },
        )
        if (wide) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Column(Modifier.weight(1f)) {
                    OrderSummary(vm)
                    Spacer(Modifier.height(12.dp))
                    PaperCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("CATATAN", style = MaterialTheme.typography.labelSmall, color = p.muted)
                            Spacer(Modifier.height(8.dp))
                            KaskuField(note, { note = it }, "Catatan (opsional)", placeholder = "Contoh: tanpa sambal")
                        }
                    }
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    PaymentPanel(
                        method, ::setMethod, paidText, { v -> paidText = v.filter { it.isDigit() }.take(9) },
                        totals.total, change, remaining, customer?.name, { showCustomer = true },
                        error, onChangeMethod = ::setMethod, onConfirm = ::confirm, isBon = isBon, isCash = isCash, methods = methods,
                    )
                }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                PaymentPanel(
                    method, ::setMethod, paidText, { v -> paidText = v.filter { it.isDigit() }.take(9) },
                    totals.total, change, remaining, customer?.name, { showCustomer = true },
                    error, onChangeMethod = ::setMethod, onConfirm = ::confirm, isBon = isBon, isCash = isCash, methods = methods,
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showCustomer) {
        CustomerPicker(vm, customerId) { id ->
            customerId = id
            showCustomer = false
        }
    }
}

@Composable
private fun OrderSummary(vm: AppViewModel) {
    val p = Kasku.palette
    val totals = vm.totals()
    PaperCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("RINGKASAN", style = MaterialTheme.typography.labelSmall, color = p.muted)
            Spacer(Modifier.height(10.dp))
            vm.cart.forEach { line ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(
                        "${line.qty.asQty()} × ${line.product.name}", style = MaterialTheme.typography.bodySmall,
                        color = p.inkSoft, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Text((line.product.price * line.qty).toLong().asRupiah(), style = MaterialTheme.typography.bodySmall, color = p.ink)
                }
            }
            DottedRule(Modifier.padding(vertical = 8.dp))
            Row {
                Text("Subtotal", style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.weight(1f))
                Text(totals.subtotal.asRupiah(), style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
            if (totals.discount > 0) Row {
                Text("Diskon", style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.weight(1f))
                Text("-" + totals.discount.asRupiah(), style = MaterialTheme.typography.bodySmall, color = p.tomato)
            }
            if (totals.tax > 0) Row {
                Text("Pajak (${vm.settings.taxPercent}%)", style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.weight(1f))
                Text(totals.tax.asRupiah(), style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("TOTAL", style = MaterialTheme.typography.labelSmall, color = p.muted)
                Spacer(Modifier.weight(1f))
                Text(
                    totals.total.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    fontSize = 26.sp, color = p.ink,
                )
            }
        }
    }
}

@Composable
private fun PaymentPanel(
    method: String,
    onMethod: (String) -> Unit,
    paidText: String,
    onPaid: (String) -> Unit,
    total: Long,
    change: Long,
    remaining: Long,
    customerName: String?,
    onPickCustomer: () -> Unit,
    error: String?,
    onChangeMethod: (String) -> Unit,
    onConfirm: () -> Unit,
    isBon: Boolean,
    isCash: Boolean,
    methods: List<PaymentMethod>,
) {
    val p = Kasku.palette
    Column {
        Text("TAGIHAN", style = MaterialTheme.typography.labelSmall, color = p.muted)
        Spacer(Modifier.height(6.dp))
        Text(
            total.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
            fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-1).sp, color = p.ink,
        )
        Spacer(Modifier.height(16.dp))
        Text("METODE", style = MaterialTheme.typography.labelSmall, color = p.muted)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            methods.forEach { pm -> KaskuChip(pm.name, method == pm.code) { onMethod(pm.code) } }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth().clickable(
                interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onPickCustomer
            ).clip(RoundedCornerShape(12.dp)).background(p.surface).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Person, null, Modifier.size(18.dp), tint = p.muted)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (customerName == null) "Pilih pelanggan" else customerName,
                    style = MaterialTheme.typography.titleSmall, color = if (customerName == null) p.muted else p.ink,
                )
                Text(
                    if (isBon) "Wajib untuk bon" else "Opsional, untuk struk & piutang",
                    style = MaterialTheme.typography.labelSmall, color = p.muted,
                )
            }
            Text("Pilih", style = MaterialTheme.typography.labelLarge, color = p.leaf)
        }
        if (isCash || isBon) {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (isBon) "UANG MUKA" else "UANG DITERIMA",
                    style = MaterialTheme.typography.labelSmall, color = p.muted,
                )
                Spacer(Modifier.weight(1f))
                if (paidText.isNotEmpty()) {
                    Text("hapus", style = MaterialTheme.typography.labelSmall, color = p.tomato,
                        modifier = Modifier.clickable { onPaid("") })
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(p.surface)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (paidText.isEmpty()) "Rp0" else (paidText.toLongOrNull() ?: 0L).asRupiah(),
                    fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp,
                    color = if (paidText.isEmpty()) p.muted else p.ink,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Uang pas", "20.000", "50.000", "100.000").forEach { quick ->
                    val value = if (quick == "Uang pas") total else quick.replace(".", "").toLongOrNull() ?: 0L
                    Surface(
                        onClick = { onPaid(value.toString()) }, shape = RoundedCornerShape(8.dp),
                        color = p.surfaceAlt,
                    ) {
                        Text(
                            quick, style = MaterialTheme.typography.labelMedium, color = p.inkSoft,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            PayPad(
                onDigit = { d -> onPaid((paidText + d).take(9)) },
                onBack = { onPaid(paidText.dropLast(1)) },
                onClear = { onPaid("") },
            )
            Spacer(Modifier.height(10.dp))
            if (isCash) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Kembalian", style = MaterialTheme.typography.bodySmall, color = p.muted)
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (paidText.isNotEmpty() && change > 0) change.asRupiah() else "Rp0",
                        style = MaterialTheme.typography.titleMedium, color = if (change > 0) p.leaf else p.inkSoft,
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Sisa jadi bon", style = MaterialTheme.typography.bodySmall, color = p.muted)
                    Spacer(Modifier.weight(1f))
                    Text(remaining.asRupiah(), style = MaterialTheme.typography.titleMedium, color = if (remaining > 0) p.tomato else p.leaf)
                }
            }
        } else {
            Spacer(Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = p.leaf.copy(alpha = .08f)) {
                Text(
                    "Pembayaran ${methodLabel(method)} dianggap pas ${total.asRupiah()}.",
                    style = MaterialTheme.typography.bodySmall, color = p.leaf,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        if (error != null) {
            Text(error, style = MaterialTheme.typography.bodySmall, color = p.danger, modifier = Modifier.padding(bottom = 8.dp))
        }
        KaskuButton(
            if (isBon) "Simpan bon" else "Simpan pembayaran",
            onConfirm, Modifier.fillMaxWidth(), icon = Icons.Outlined.Check,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Struk bisa dibagikan setelah pembayaran.",
            style = MaterialTheme.typography.labelSmall, color = p.muted, modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CustomerPicker(vm: AppViewModel, selected: Long?, onPick: (Long?) -> Unit) {
    val p = Kasku.palette
    var q by remember { mutableStateOf("") }
    val list = vm.customers.filter { q.isBlank() || it.name.contains(q, ignoreCase = true) || it.phone?.contains(q) == true }
    Dialog(onDismissRequest = { onPick(null) }) {
        Surface(shape = RoundedCornerShape(20.dp), color = p.bg) {
            Column(Modifier.padding(18.dp).width(340.dp).height(480.dp)) {
                Text("Pilih pelanggan", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(10.dp))
                KaskuSearch(q, { q = it }, "Cari nama atau nomor...")
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(p.surface)
                        .clickable { onPick(null) }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Tanpa pelanggan", style = MaterialTheme.typography.titleSmall, color = p.ink)
                    Spacer(Modifier.weight(1f))
                    if (selected == null) StatusPill("dipilih", StatusTone.Good)
                }
                Spacer(Modifier.height(4.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    list.forEach { c ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onPick(c.id) }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Avatar(c.name, 32.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(c.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                if (!c.phone.isNullOrBlank()) Text(c.phone, style = MaterialTheme.typography.bodySmall, color = p.muted)
                            }
                            if (c.debt > 0) Text(c.debt.asRupiah(), style = MaterialTheme.typography.labelSmall, color = p.tomato)
                        }
                    }
                    if (list.isEmpty()) {
                        Text(
                            "Belum ada pelanggan. Tambahkan dari menu Pelanggan.",
                            style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(vertical = 16.dp),
                        )
                    }
                }
                KaskuButton("Tutup", { onPick(null) }, Modifier.fillMaxWidth(), tone = ButtonTone.Ghost)
            }
        }
    }
}

@Composable
fun ReceiptScreen(vm: AppViewModel) {
    val p = Kasku.palette
    val context = LocalContext.current
    val page = vm.page as? Page.Receipt
    val id = page?.id ?: 0L
    val data: TxnWithLines? = remember(id) { vm.repo.txnDetail(id) }

    if (data == null) {
        EmptyState("Struk tidak ditemukan.", "Transaksi mungkin sudah dihapus.")
        return
    }
    val txn = data.txn
    val receiptText = remember(data) { buildReceiptText(vm.settings, txn, data.lines) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        TopBar("Struk", subtitle = txn.code, onBack = { vm.tab(Page.Kasir) })
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ReceiptPaper(vm, data)
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KaskuButton("Bagikan", { context.shareText(receiptText, "Struk ${txn.code}") }, Modifier.weight(1f), icon = Icons.Outlined.Share)
            KaskuButton("Transaksi baru", { vm.tab(Page.Kasir) }, Modifier.weight(1f), tone = ButtonTone.Ghost)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Tersimpan di perangkat. Belum tercetak karena printer belum diatur.",
            style = MaterialTheme.typography.labelSmall, color = p.muted, modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun ReceiptPaper(vm: AppViewModel, data: TxnWithLines) {
    val txn = data.txn
    val paper = Color(0xFFFDFBF2)
    val ink = Color(0xFF1C1B17)
    val soft = Color(0xFF6E6A5E)
    val line = Color(0xFFD9D3C2)
    Surface(
        shape = RoundedCornerShape(3.dp), color = paper, modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        border = BorderStroke(1.dp, Color(0xFFE7E0CE)),
    ) {
        Box {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (vm.settings.showLogo) {
                        Text(
                            "K A S K U", fontFamily = FontFamily.Monospace, fontSize = 9.sp,
                            letterSpacing = 2.5.sp, color = soft,
                        )
                        Spacer(Modifier.height(5.dp))
                    }
                    Text(
                        vm.settings.storeName.uppercase(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                        fontSize = 17.sp, color = ink, letterSpacing = 0.6.sp,
                    )
                    if (vm.settings.showAddress && vm.settings.address.isNotBlank()) Text(vm.settings.address, fontSize = 10.sp, color = soft, textAlign = TextAlign.Center)
                    if (vm.settings.showAddress && vm.settings.phone.isNotBlank()) Text(vm.settings.phone, fontSize = 10.sp, color = soft)
                }
                Spacer(Modifier.height(12.dp))
                DottedRule(color = line)
                Spacer(Modifier.height(10.dp))
                ReceiptMeta("No", txn.code, ink, soft)
                ReceiptMeta("Tanggal", txn.createdAt.asDateTime(), ink, soft)
                if (vm.settings.showCashier) ReceiptMeta("Kasir", txn.cashier, ink, soft)
                if (!txn.customerName.isNullOrBlank()) ReceiptMeta("Pelanggan", txn.customerName, ink, soft)
                ReceiptMeta("Tipe", orderTypeLabel(txn.orderType), ink, soft)
                Spacer(Modifier.height(8.dp))
                DottedRule(color = line)
                Spacer(Modifier.height(8.dp))
                data.lines.forEach { l ->
                    Text(l.name, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = ink)
                    if (!l.variantName.isNullOrBlank()) {
                        Text("  varian: ${l.variantName}", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = soft)
                    }
                    if (!l.modifiersJson.isNullOrBlank()) {
                        runCatching {
                            val arr = JSONArray(l.modifiersJson)
                            for (i in 0 until arr.length()) {
                                val o = arr.getJSONObject(i)
                                Text(
                                    "+ ${o.optString("option")}" + if (o.optLong("price") > 0) " (${o.optLong("price").asRupiah()})" else "",
                                    fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = soft,
                                )
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            "${l.qty.asQty()} x ${l.price.asRupiah()}", fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp, color = soft, modifier = Modifier.weight(1f),
                        )
                        Text((l.subtotal - l.discount).asRupiah(), fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = ink)
                    }
                    if (l.discount > 0) Text("  diskon -${l.discount.asRupiah()}", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = soft)
                    if (!l.note.isNullOrBlank()) Text("  catatan: ${l.note}", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = soft)
                    Spacer(Modifier.height(4.dp))
                }
                DottedRule(color = line)
                Spacer(Modifier.height(8.dp))
                ReceiptLine("Subtotal", txn.subtotal.asRupiah(), ink, soft)
                if (txn.discount > 0 && vm.settings.showDiscount) ReceiptLine("Diskon", "-" + txn.discount.asRupiah(), ink, soft)
                if (txn.tax > 0) ReceiptLine("Pajak", txn.tax.asRupiah(), ink, soft)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth()) {
                    Text("TOTAL", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ink)
                    Spacer(Modifier.weight(1f))
                    Text(
                        txn.total.asRupiah(), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                        fontSize = 13.sp, color = ink,
                    )
                }
                if (vm.settings.showPayment) {
                    Spacer(Modifier.height(4.dp))
                    ReceiptLine(methodLabel(txn.method), txn.paid.asRupiah(), ink, soft)
                    if (txn.change > 0) ReceiptLine("Kembali", txn.change.asRupiah(), ink, soft)
                }
                if (!txn.note.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Catatan: ${txn.note}", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = soft)
                }
                if (vm.settings.showFooter) {
                    Spacer(Modifier.height(12.dp))
                    DottedRule(color = line)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        vm.settings.receiptFooter,
                        fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = soft,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (vm.settings.showLogo) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "K A S K U", fontFamily = FontFamily.Monospace, fontSize = 9.sp,
                        letterSpacing = 3.sp, color = soft, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                    )
                }
            }
            if (txn.status == "PAID") {
                Surface(
                    shape = RoundedCornerShape(3.dp), color = Color.Transparent,
                    border = BorderStroke(2.dp, Color(0xFFC24A32)),
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 74.dp, end = 14.dp).rotate(-9f),
                ) {
                    Text(
                        "LUNAS", color = Color(0xFFC24A32), fontWeight = FontWeight.Bold,
                        fontSize = 11.sp, letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceiptMeta(label: String, value: String, ink: Color, soft: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        Text(label, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = soft, modifier = Modifier.width(70.dp))
        Text(value, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = ink)
    }
}

@Composable
private fun ReceiptLine(label: String, value: String, ink: Color, soft: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        Text(label, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = soft, modifier = Modifier.weight(1f))
        Text(value, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = ink)
    }
}


@Composable
private fun PayPad(onDigit: (String) -> Unit, onBack: () -> Unit, onClear: () -> Unit) {
    val p = Kasku.palette
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "C", "0", "<")
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        keys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                row.forEach { k ->
                    Surface(
                        onClick = {
                            when (k) {
                                "C" -> onClear()
                                "<" -> onBack()
                                else -> onDigit(k)
                            }
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(10.dp), color = p.surface,
                        border = BorderStroke(1.dp, p.line),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (k == "<") Icon(Icons.Outlined.Backspace, null, Modifier.size(17.dp), tint = p.inkSoft)
                            else Text(
                                k, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp, color = if (k == "C") p.tomato else p.ink,
                            )
                        }
                    }
                }
            }
        }
    }
}
