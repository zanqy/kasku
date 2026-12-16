package com.zanqy.kasku.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.data.Product
import com.zanqy.kasku.data.Purchase
import com.zanqy.kasku.data.PurchaseDraftItem
import com.zanqy.kasku.util.asDate
import com.zanqy.kasku.util.asDateTime
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun PurchasesScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var version by remember { mutableStateOf(0) }
    val list = remember(version) { vm.repo.purchases() }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar("Pembelian", subtitle = "${list.size} catatan", onBack = { vm.back() }) {
            KaskuButton("Tambah", { vm.navigate(com.zanqy.kasku.Page.PurchaseForm) }, icon = Icons.Outlined.Add)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (list.isEmpty()) {
                EmptyState("Belum ada pembelian.", "Catat belanja stok supaya batch dan modal tercatat.", icon = Icons.Outlined.ShoppingBag)
            } else {
                list.forEach { pur ->
                    PurchaseCard(vm, pur)
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PurchaseCard(vm: AppViewModel, pur: Purchase) {
    val p = Kasku.palette
    val items = remember(pur.id) { vm.repo.purchaseItems(pur.id) }
    PaperCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(pur.code, style = MaterialTheme.typography.labelSmall, color = p.muted)
                    Text(pur.supplier ?: "Tanpa supplier", style = MaterialTheme.typography.titleMedium, color = p.ink)
                    Text(pur.createdAt.asDateTime(), style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
                Text(pur.total.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = p.ink)
            }
            if (items.isNotEmpty()) {
                DottedRule(Modifier.padding(vertical = 8.dp))
                items.take(4).forEach { it ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Text(it.name, style = MaterialTheme.typography.bodySmall, color = p.ink, modifier = Modifier.weight(1f))
                        Text("${it.qty.asQty()} × ${it.cost.asRupiah()}", style = MaterialTheme.typography.labelSmall, color = p.muted)
                    }
                }
                if (items.size > 4) Text("+${items.size - 4} item lain", style = MaterialTheme.typography.labelSmall, color = p.muted)
            }
            if (!pur.note.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(pur.note ?: "", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
        }
    }
}

@Composable
fun PurchaseFormScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var supplier by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf<List<PurchaseDraftItem>>(emptyList()) }
    var picker by remember { mutableStateOf(false) }
    var pickingFor by remember { mutableStateOf<Product?>(null) }
    var err by remember { mutableStateOf<String?>(null) }
    val total = draft.sumOf { (it.cost * it.qty).toLong() }
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        TopBar("Catat Pembelian", subtitle = "Stok masuk, batch, dan harga beli", onBack = { vm.back() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            KaskuField(supplier, { supplier = it.take(60) }, "Supplier (opsional)", placeholder = "Nama pemasok")
            Spacer(Modifier.height(10.dp))
            KaskuField(note, { note = it.take(100) }, "Catatan (opsional)", placeholder = "No. nota / keterangan")
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("ITEM DIBELI", style = MaterialTheme.typography.labelSmall, color = p.muted, modifier = Modifier.weight(1f))
                KaskuButton("Tambah item", { picker = true }, tone = ButtonTone.Ghost, icon = Icons.Outlined.Add)
            }
            if (draft.isEmpty()) {
                Text("Belum ada item. Ketuk Tambah item untuk memilih produk.", style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(vertical = 10.dp))
            } else {
                PaperCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        draft.forEachIndexed { i, d ->
                            if (i > 0) DottedRule(Modifier.padding(vertical = 8.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(d.product.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    Text(
                                        "${d.qty.asQty()} ${d.product.unit} × ${d.cost.asRupiah()}" +
                                            (if (d.batchNo.isNotBlank()) " · batch ${d.batchNo}" else "") +
                                            (d.expiryAt?.let { " · exp ${it.asDate()}" } ?: ""),
                                        style = MaterialTheme.typography.labelSmall, color = p.muted,
                                    )
                                }
                                Text((d.cost * d.qty).toLong().asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.ink)
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    onClick = { draft = draft.filterIndexed { j, _ -> j != i } },
                                    shape = RoundedCornerShape(8.dp), color = p.surfaceAlt,
                                ) {
                                    Text("Hapus", style = MaterialTheme.typography.labelSmall, color = p.tomato, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
            if (err != null) Text(err ?: "", style = MaterialTheme.typography.bodySmall, color = p.danger, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(14.dp))
            PaperCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("TOTAL PEMBELIAN", style = MaterialTheme.typography.labelSmall, color = p.muted, modifier = Modifier.weight(1f))
                    Text(total.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall, color = p.ink)
                }
            }
            Spacer(Modifier.height(10.dp))
            KaskuButton("Simpan Pembelian", {
                if (draft.isEmpty()) { err = "Tambahkan minimal satu item."; return@KaskuButton }
                val res = vm.repo.createPurchase(supplier, note, draft)
                if (res != null) { vm.refreshCatalog(); vm.back() } else err = "Pembelian gagal disimpan."
            }, Modifier.fillMaxWidth(), enabled = draft.isNotEmpty())
            Spacer(Modifier.height(26.dp))
        }
    }
    if (picker) {
        ProductPickerDialog(vm, onClose = { picker = false }) { prod ->
            picker = false
            pickingFor = prod
        }
    }
    pickingFor?.let { prod ->
        PurchaseItemDialog(prod = prod, onClose = { pickingFor = null }) { item ->
            draft = draft + item
            pickingFor = null
        }
    }
}

@Composable
private fun ProductPickerDialog(vm: AppViewModel, onClose: () -> Unit, onPick: (Product) -> Unit) {
    val p = Kasku.palette
    var query by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(22.dp), color = p.bg) {
            Column(Modifier.padding(18.dp).width(380.dp).height(520.dp)) {
                Text("Pilih produk", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(10.dp))
                KaskuSearch(query, { query = it }, "Cari produk...")
                Spacer(Modifier.height(8.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    vm.products.filter { query.isBlank() || it.name.contains(query, true) }.forEach { item ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onPick(item) }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                Text("${item.stock.asQty()} ${item.unit} · modal ${item.cost.asRupiah()}", style = MaterialTheme.typography.labelSmall, color = p.muted)
                            }
                        }
                        DottedRule()
                    }
                }
                KaskuButton("Tutup", onClose, Modifier.fillMaxWidth(), tone = ButtonTone.Ghost)
            }
        }
    }
}

@Composable
private fun PurchaseItemDialog(prod: Product, onClose: () -> Unit, onAdd: (PurchaseDraftItem) -> Unit) {
    val p = Kasku.palette
    var qty by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf(prod.cost.toString()) }
    var batch by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    val fmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(22.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(350.dp).verticalScroll(rememberScrollState())) {
                Text("Tambah item", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text(prod.name + " · stok ${prod.stock.asQty()} ${prod.unit}", style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KaskuField(qty, { v -> qty = v.filter { c -> c.isDigit() || c == '.' } }, "Jumlah (${prod.unit})", Modifier.weight(1f), keyboardType = KeyboardType.Decimal, placeholder = "0")
                    KaskuField(cost, { v -> cost = v.filter { it.isDigit() }.take(9) }, "Harga beli / ${prod.unit}", Modifier.weight(1f), keyboardType = KeyboardType.Number, placeholder = prod.cost.toString())
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KaskuField(batch, { batch = it.take(24) }, "Nomor batch (opsional)", Modifier.weight(1f), placeholder = "B-001")
                    KaskuField(expiry, { expiry = it.take(10) }, "Expired (opsional)", Modifier.weight(1f), placeholder = "2026-12-31")
                }
                if (err != null) Text(err ?: "", style = MaterialTheme.typography.bodySmall, color = p.danger, modifier = Modifier.padding(top = 6.dp))
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onClose, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Tambahkan", {
                        val q = qty.toDoubleOrNull() ?: 0.0
                        if (q <= 0) { err = "Jumlah harus lebih dari 0."; return@KaskuButton }
                        val exp = if (expiry.isBlank()) null else runCatching {
                            val d = fmt.parse(expiry) ?: return@runCatching null
                            Calendar.getInstance().apply { timeInMillis = d.time; set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59) }.timeInMillis
                        }.getOrNull()
                        if (expiry.isNotBlank() && exp == null) { err = "Format expired YYYY-MM-DD."; return@KaskuButton }
                        onAdd(PurchaseDraftItem(prod, q, cost.toLongOrNull() ?: prod.cost, batch, exp))
                    }, Modifier.weight(1.2f))
                }
            }
        }
    }
}
