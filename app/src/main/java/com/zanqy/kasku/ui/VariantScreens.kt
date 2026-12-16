package com.zanqy.kasku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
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
import com.zanqy.kasku.data.ProductVariant
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah

@Composable
fun VariantsScreen(vm: AppViewModel, productId: Long) {
    val p = Kasku.palette
    val product = remember(productId, vm.products) { vm.products.firstOrNull { it.id == productId } ?: vm.repo.product(productId) }
    var version by remember { mutableStateOf(0) }
    val variants = remember(productId, version) { vm.repo.variants(productId) }
    var editing by remember { mutableStateOf<ProductVariant?>(null) }
    var adding by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar("Varian", subtitle = product?.name ?: "Produk", onBack = { vm.back() }) {
            KaskuButton("Tambah", { adding = true }, icon = Icons.Outlined.Add)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text("Varian wajib dipilih saat jual. Stok varian berkurang otomatis; harga jual memakai harga varian.", style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(bottom = 10.dp))
            if (variants.isEmpty()) {
                EmptyState("Belum ada varian.", "Tambahkan misalnya Ukuran: Kecil, Sedang, Besar.", icon = Icons.Outlined.Add)
            } else {
                PaperCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        variants.forEachIndexed { i, v ->
                            if (i > 0) DottedRule(Modifier.padding(vertical = 8.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(v.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    Text("Stok ${v.stock.asQty()} ${product?.unit ?: "pcs"} · modal ${v.cost.asRupiah()}", style = MaterialTheme.typography.labelSmall, color = p.muted)
                                }
                                Text(v.price.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium, color = p.ink)
                                Spacer(Modifier.width(8.dp))
                                KaskuButton("Ubah", { editing = v }, tone = ButtonTone.Ghost)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (adding || editing != null) {
        VariantDialog(
            vm = vm,
            initial = editing,
            productId = productId,
            onClose = { adding = false; editing = null },
            onSaved = { version++; adding = false; editing = null },
        )
    }
}

@Composable
private fun VariantDialog(
    vm: AppViewModel,
    initial: ProductVariant?,
    productId: Long,
    onClose: () -> Unit,
    onSaved: () -> Unit,
) {
    val p = Kasku.palette
    var name by remember(initial?.id) { mutableStateOf(initial?.name ?: "") }
    var price by remember(initial?.id) { mutableStateOf(initial?.price?.toString() ?: "") }
    var cost by remember(initial?.id) { mutableStateOf(initial?.cost?.toString() ?: "") }
    var stock by remember(initial?.id) { mutableStateOf(initial?.stock?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "0") }
    var err by remember { mutableStateOf<String?>(null) }
    Dialog(onDismissRequest = onClose) {
        Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(340.dp).verticalScroll(rememberScrollState())) {
                Text(if (initial == null) "Tambah varian" else "Ubah varian", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(12.dp))
                KaskuField(name, { name = it.take(40) }, "Nama varian", placeholder = "Contoh: Besar")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KaskuField(price, { v -> price = v.filter { it.isDigit() }.take(9) }, "Harga jual", Modifier.weight(1f), keyboardType = KeyboardType.Number, placeholder = "0")
                    KaskuField(cost, { v -> cost = v.filter { it.isDigit() }.take(9) }, "Harga modal", Modifier.weight(1f), keyboardType = KeyboardType.Number, placeholder = "0")
                }
                Spacer(Modifier.height(10.dp))
                KaskuField(stock, { v -> stock = v.filter { c -> c.isDigit() || c == '.' } }, "Stok varian", keyboardType = KeyboardType.Decimal, placeholder = "0")
                if (err != null) Text(err ?: "", style = MaterialTheme.typography.bodySmall, color = p.danger, modifier = Modifier.padding(top = 6.dp))
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (initial != null) {
                        KaskuButton("Hapus", { vm.repo.deleteVariant(initial.id); onSaved() }, Modifier.weight(1f), tone = ButtonTone.Tomato)
                    }
                    KaskuButton("Simpan", {
                        if (name.isBlank()) { err = "Nama varian wajib diisi."; return@KaskuButton }
                        val pv = price.toLongOrNull() ?: 0L
                        if (pv <= 0) { err = "Harga varian harus lebih dari 0."; return@KaskuButton }
                        vm.repo.saveVariant(ProductVariant(initial?.id ?: 0L, productId, name, pv, cost.toLongOrNull() ?: 0L, stock.toDoubleOrNull() ?: 0.0))
                        onSaved()
                    }, Modifier.weight(1.2f))
                }
                Spacer(Modifier.height(6.dp))
                KaskuButton("Batal", onClose, Modifier.fillMaxWidth(), tone = ButtonTone.Ghost)
            }
        }
    }
}
