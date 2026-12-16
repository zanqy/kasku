package com.zanqy.kasku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.data.Product
import com.zanqy.kasku.util.asDate
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah

@Composable
fun StockScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var filter by remember { mutableStateOf("all") }
    var q by remember { mutableStateOf("") }
    var adjust by remember { mutableStateOf<Product?>(null) }
    val list = remember(vm.products, filter, q) {
        vm.products.filter { prod ->
            val pass = when (filter) {
                "low" -> prod.minStock > 0 && prod.stock <= prod.minStock
                "out" -> prod.stock <= 0
                else -> true
            }
            pass && (q.isBlank() || prod.name.contains(q, true))
        }
    }
    val totalValue = vm.products.sumOf { (it.stock.coerceAtLeast(0.0) * it.cost).toLong() }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar("Stok", subtitle = "${vm.products.size} produk · nilai ${totalValue.asRupiah()}") {
            KaskuButton("Tambah", { vm.navigate(com.zanqy.kasku.Page.StockAdd) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
            KaskuChip("Semua", filter == "all") { filter = "all" }
            KaskuChip("Menipis", filter == "low") { filter = "low" }
            KaskuChip("Habis", filter == "out") { filter = "out" }
        }
        KaskuSearch(q, { q = it }, "Cari produk...")
        Spacer(Modifier.height(8.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (list.isEmpty()) {
                EmptyState("Tidak ada produk.", "Ubah filter atau tambah produk dulu.", icon = Icons.Outlined.Inventory2)
            } else {
                list.forEachIndexed { i, product ->
                    if (i > 0) DottedRule()
                    StockRow(product) { adjust = product }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    adjust?.let { product -> AdjustDialog(vm, product) { adjust = null } }
}

@Composable
private fun StockRow(product: Product, onClick: () -> Unit) {
    val p = Kasku.palette
    val low = product.minStock > 0 && product.stock <= product.minStock
    val target = (product.minStock * 3).coerceAtLeast(1.0)
    val fraction = (product.stock / target).coerceIn(0.0, 1.0).toFloat()
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp).clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(54.dp)) {
            Text(
                product.name.take(1).uppercase(), fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                fontSize = 22.sp, color = p.leaf,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(product.name, style = MaterialTheme.typography.titleSmall, color = p.ink, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth(0.8f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(p.surfaceAlt)) {
                Box(Modifier.fillMaxWidth(fraction).height(4.dp).clip(RoundedCornerShape(2.dp)).background(if (low) p.tomato else p.leaf))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${product.stock.asQty()} ${product.unit}",
                style = MaterialTheme.typography.titleSmall, color = if (low) p.danger else p.ink,
            )
            Text("min ${product.minStock.asQty()}", style = MaterialTheme.typography.labelSmall, color = p.muted)
        }
    }
}

@Composable
private fun AdjustDialog(vm: AppViewModel, product: Product, onClose: () -> Unit) {
    val p = Kasku.palette
    var value by remember(product.id, product.stock) {
        mutableStateOf(if (product.stock % 1.0 == 0.0) product.stock.toLong().toString() else product.stock.toString())
    }
    var note by remember { mutableStateOf("") }
    val moves = remember(product.id, vm.products) { vm.repo.stockMoves(product.id, 6) }
    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(20.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(340.dp).height(520.dp)) {
                Text("Penyesuaian stok", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Text(product.name, style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Stok sekarang", style = MaterialTheme.typography.bodySmall, color = p.muted)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${product.stock.asQty()} ${product.unit}",
                        style = MaterialTheme.typography.titleMedium, color = p.ink,
                    )
                }
                Spacer(Modifier.height(12.dp))
                KaskuField(
                    value, { v -> value = v.filter { it.isDigit() || it == '.' } }, "Stok baru (${product.unit})",
                    keyboardType = KeyboardType.Decimal,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("-1", "+1", "+5", "0").forEach { q ->
                        Surface(
                            onClick = {
                                val cur = value.toDoubleOrNull() ?: 0.0
                                val next = when (q) {
                                    "-1" -> cur - 1
                                    "+1" -> cur + 1
                                    "+5" -> cur + 5
                                    else -> 0.0
                                }
                                value = if (next % 1.0 == 0.0) next.toLong().toString() else next.toString()
                            },
                            shape = RoundedCornerShape(8.dp), color = p.surface,
                        ) {
                            Text(q, style = MaterialTheme.typography.labelMedium, color = p.inkSoft, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                KaskuField(note, { note = it }, "Alasan", placeholder = "Contoh: stok opname, rusak")
                Spacer(Modifier.height(12.dp))
                Text("RIWAYAT", style = MaterialTheme.typography.labelSmall, color = p.muted)
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    if (moves.isEmpty()) {
                        Text("Belum ada pergerakan.", style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(vertical = 8.dp))
                    } else moves.forEach { m ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text(m.type, style = MaterialTheme.typography.labelMedium, color = p.ink)
                                Text(m.createdAt.asDate("d MMM, HH:mm"), style = MaterialTheme.typography.labelSmall, color = p.muted)
                            }
                            Text(
                                (if (m.delta >= 0) "+" else "") + m.delta.asQty(),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (m.delta >= 0) p.leaf else p.tomato,
                            )
                        }
                        DottedRule()
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onClose, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Simpan", {
                        val target = value.toDoubleOrNull() ?: product.stock
                        vm.adjustStock(product.id, target, note.ifBlank { "Penyesuaian manual" })
                        onClose()
                    }, Modifier.weight(1.3f))
                }
            }
        }
    }
}
