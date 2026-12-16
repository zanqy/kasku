package com.zanqy.kasku.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.Page
import com.zanqy.kasku.data.Product
import com.zanqy.kasku.util.asDate
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductsScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var q by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf<Long?>(null) }
    var showCategories by remember { mutableStateOf(false) }
    val list = remember(vm.products, q, cat) {
        vm.products.filter { (cat == null || it.categoryId == cat) && (q.isBlank() || it.name.contains(q, true) || it.barcode?.contains(q) == true) }
    }
    val low = vm.products.count { it.minStock > 0 && it.stock <= it.minStock }
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        TopBar("Produk", subtitle = "${vm.products.size} produk aktif · ${vm.categories.size} kategori") {
            KaskuButton("Baru", { vm.navigate(Page.ProductEditor()) }, icon = Icons.Outlined.Add)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
            MetricTile("Produk", "${vm.products.size}", Modifier.weight(1f))
            MetricTile("Stok menipis", "$low", Modifier.weight(1f), accent = if (low > 0) p.danger else p.ink)
            MetricTile("Nilai stok", vm.products.sumOf { (it.stock * it.cost).toLong() }.asRupiah(), Modifier.weight(1.4f))
        }
        KaskuSearch(q, { q = it }, "Cari produk...")
        Spacer(Modifier.height(8.dp))
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            KaskuChip("Semua", cat == null, count = vm.products.size) { cat = null }
            vm.categories.forEach { c ->
                KaskuChip(c.name, cat == c.id, count = c.productCount) { cat = if (cat == c.id) null else c.id }
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.End) {
            Text(
                "Kelola kategori", style = MaterialTheme.typography.labelMedium, color = p.leaf,
                modifier = Modifier.clickable { showCategories = true }.padding(6.dp),
            )
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (list.isEmpty()) {
                EmptyState("Belum ada produk.", "Tekan Baru untuk menambah produk pertamamu.", icon = Icons.Outlined.Inventory2)
                KaskuButton("Muat contoh produk", { vm.seedDemo() }, Modifier.fillMaxWidth().padding(horizontal = 20.dp), tone = ButtonTone.Ghost)
            } else {
                list.forEachIndexed { i, product ->
                    if (i > 0) DottedRule()
                    ProductRow(product, onClick = { vm.navigate(Page.ProductEditor(product.id)) }) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(product.price.asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.ink)
                            Text(
                                "${product.stock.asQty()} ${product.unit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (product.minStock > 0 && product.stock <= product.minStock) p.danger else p.muted,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (showCategories) CategoryManager(vm) { showCategories = false }
}

@Composable
private fun CategoryManager(vm: AppViewModel, onClose: () -> Unit) {
    val p = Kasku.palette
    var name by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(20.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(340.dp)) {
                Text("Kategori", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text("Dipakai untuk mengelompokkan produk.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        KaskuField(name, { name = it }, "Kategori baru", placeholder = "Contoh: Minuman")
                    }
                    Spacer(Modifier.width(8.dp))
                    KaskuButton("Tambah", {
                        if (name.isNotBlank()) { vm.repo.addCategory(name); vm.refreshCatalog(); name = "" }
                    }, icon = Icons.Outlined.Add)
                }
                Spacer(Modifier.height(12.dp))
                Column(Modifier.height(260.dp).verticalScroll(rememberScrollState())) {
                    vm.categories.forEach { c ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(c.name, style = MaterialTheme.typography.titleSmall, color = p.ink, modifier = Modifier.weight(1f))
                            Text("${c.productCount} produk", style = MaterialTheme.typography.labelSmall, color = p.muted)
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                onClick = { vm.repo.deleteCategory(c.id); vm.refreshCatalog() },
                                shape = CircleShape, color = p.surfaceAlt,
                            ) { Icon(Icons.Outlined.DeleteOutline, null, Modifier.padding(6.dp).size(15.dp), tint = p.danger) }
                        }
                        DottedRule()
                    }
                }
                Spacer(Modifier.height(10.dp))
                KaskuButton("Selesai", onClose, Modifier.fillMaxWidth(), tone = ButtonTone.Ghost)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductEditorScreen(vm: AppViewModel) {
    val p = Kasku.palette
    val page = vm.page as? Page.ProductEditor
    val id = page?.id ?: 0L
    val existing = remember(id, vm.products) { vm.products.firstOrNull { it.id == id } }
    var name by remember(id) { mutableStateOf(existing?.name ?: "") }
    var price by remember(id) { mutableStateOf(existing?.price?.toString() ?: "") }
    var cost by remember(id) { mutableStateOf(existing?.cost?.toString() ?: "") }
    var stock by remember(id) { mutableStateOf(existing?.stock?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "0") }
    var minStock by remember(id) { mutableStateOf(existing?.minStock?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "0") }
    var unit by remember(id) { mutableStateOf(existing?.unit ?: "pcs") }
    var barcode by remember(id) { mutableStateOf(existing?.barcode ?: "") }
    var categoryId by remember(id) { mutableStateOf(existing?.categoryId) }
    var priceTakeaway by remember(id) { mutableStateOf(existing?.priceTakeaway?.toString() ?: "") }
    var priceDelivery by remember(id) { mutableStateOf(existing?.priceDelivery?.toString() ?: "") }
    var trackStock by remember(id) { mutableStateOf(existing?.trackStock ?: true) }
    var allowDecimal by remember(id) { mutableStateOf(existing?.allowDecimal ?: false) }
    var hasModifiers by remember(id) { mutableStateOf(existing?.hasModifiers ?: false) }
    var hasVariants by remember(id) { mutableStateOf(existing?.hasVariants ?: false) }
    var groupIds by remember(id, vm.modifierGroups) {
        mutableStateOf(
            if (existing == null) vm.modifierGroups.map { it.id }
            else vm.repo.productModifierGroupIds(existing.id).ifEmpty { vm.modifierGroups.map { it.id } }
        )
    }
    var error by remember { mutableStateOf<String?>(null) }
    val priceValue = price.toLongOrNull() ?: 0L
    val costValue = cost.toLongOrNull() ?: 0L
    val margin = priceValue - costValue
    val marginPct = if (priceValue > 0) margin * 100.0 / priceValue else 0.0

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar(if (id == 0L) "Produk baru" else "Ubah produk", onBack = { vm.back() }) {
            KaskuButton("Simpan", {
                if (name.isBlank()) { error = "Nama produk wajib diisi."; return@KaskuButton }
                if (priceValue <= 0) { error = "Harga jual harus lebih dari 0."; return@KaskuButton }
                val ok = vm.saveProduct(
                    Product(
                        id = id, name = name, categoryId = categoryId,
                        categoryName = vm.categories.firstOrNull { it.id == categoryId }?.name,
                        price = priceValue, cost = costValue,
                        stock = stock.toDoubleOrNull() ?: 0.0,
                        minStock = minStock.toDoubleOrNull() ?: 0.0,
                        unit = unit, barcode = barcode.ifBlank { null }, active = existing?.active ?: true,
                        priceTakeaway = priceTakeaway.toLongOrNull(),
                        priceDelivery = priceDelivery.toLongOrNull(),
                        trackStock = trackStock,
                        allowDecimal = allowDecimal,
                        hasModifiers = hasModifiers,
                        hasVariants = hasVariants,
                    ),
                    modifierGroupIds = if (hasModifiers) groupIds else emptyList(),
                )
                if (ok) vm.back()
            })
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("IDENTITAS", style = MaterialTheme.typography.labelSmall, color = p.muted)
                    Spacer(Modifier.height(10.dp))
                    KaskuField(name, { name = it; error = null }, "Nama produk", placeholder = "Contoh: Es Kopi Susu")
                    Spacer(Modifier.height(12.dp))
                    Text("KATEGORI", style = MaterialTheme.typography.labelSmall, color = p.muted)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        vm.categories.forEach { c ->
                            KaskuChip(c.name, categoryId == c.id) { categoryId = if (categoryId == c.id) null else c.id }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    KaskuField(barcode, { barcode = it }, "Barcode (opsional)", placeholder = "Scan atau ketik")
                    Spacer(Modifier.height(14.dp))
                    Text("PERILAKU PRODUK", style = MaterialTheme.typography.labelSmall, color = p.muted)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        KaskuChip("Tanpa stok", !trackStock) { trackStock = !trackStock }
                        KaskuChip("Qty desimal", allowDecimal) { allowDecimal = !allowDecimal }
                        KaskuChip("Add-on / Modifier", hasModifiers) { hasModifiers = !hasModifiers }
                        KaskuChip("Pakai varian", hasVariants) { hasVariants = !hasVariants }
                    }
                    if (hasVariants) {
                        Spacer(Modifier.height(10.dp))
                        Text("VARIAN PRODUK", style = MaterialTheme.typography.labelSmall, color = p.muted)
                        Spacer(Modifier.height(4.dp))
                        if (existing == null) {
                            Text("Simpan produk dulu, lalu buka lagi untuk menambah varian.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                        } else {
                            val count = remember(existing.id, vm.modifierGroups) { vm.repo.variants(existing.id).size }
                            Text("$count varian terdaftar. Varian punya harga dan stok sendiri.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                            Spacer(Modifier.height(6.dp))
                            KaskuButton("Kelola varian", { vm.navigate(Page.Variants(existing.id)) }, tone = ButtonTone.Ghost)
                        }
                    }
                    if (hasModifiers) {
                        Spacer(Modifier.height(10.dp))
                        Text("GRUP ADD-ON YANG DIPAKAI", style = MaterialTheme.typography.labelSmall, color = p.muted)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            vm.modifierGroups.forEach { g ->
                                KaskuChip(g.name, g.id in groupIds) {
                                    groupIds = if (g.id in groupIds) groupIds - g.id else groupIds + g.id
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("HARGA & STOK", style = MaterialTheme.typography.labelSmall, color = p.muted)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) {
                            KaskuField(price, { v -> price = v.filter { it.isDigit() }.take(9) }, "Harga jual", keyboardType = KeyboardType.Number, placeholder = "0")
                            Text(priceValue.asRupiah(), style = MaterialTheme.typography.labelSmall, color = p.leaf, modifier = Modifier.padding(top = 4.dp, start = 2.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            KaskuField(cost, { v -> cost = v.filter { it.isDigit() }.take(9) }, "Harga modal", keyboardType = KeyboardType.Number, placeholder = "0")
                            Text(costValue.asRupiah(), style = MaterialTheme.typography.labelSmall, color = p.muted, modifier = Modifier.padding(top = 4.dp, start = 2.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KaskuField(priceTakeaway, { v -> priceTakeaway = v.filter { it.isDigit() }.take(9) }, "Harga Take Away", Modifier.weight(1f), placeholder = "Sama dengan utama", keyboardType = KeyboardType.Number)
                        KaskuField(priceDelivery, { v -> priceDelivery = v.filter { it.isDigit() }.take(9) }, "Harga Delivery", Modifier.weight(1f), placeholder = "Sama dengan utama", keyboardType = KeyboardType.Number)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KaskuField(stock, { stock = it.filter { c -> c.isDigit() || c == '.' } }, "Stok", Modifier.weight(1f), keyboardType = KeyboardType.Decimal, enabled = trackStock)
                        KaskuField(minStock, { minStock = it.filter { c -> c.isDigit() || c == '.' } }, "Min. stok", Modifier.weight(1f), keyboardType = KeyboardType.Decimal, enabled = trackStock)
                        KaskuField(unit, { unit = it.take(8) }, "Satuan", Modifier.width(82.dp))
                    }
                    if (!trackStock) Text("Tanpa stok: stok tidak berkurang saat terjual.", style = MaterialTheme.typography.labelSmall, color = p.tomato)
                    if (allowDecimal) Text("Qty desimal aktif untuk produk ini.", style = MaterialTheme.typography.labelSmall, color = p.muted)
                    Spacer(Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(10.dp), color = p.surfaceAlt) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Margin", style = MaterialTheme.typography.bodySmall, color = p.muted)
                            Spacer(Modifier.weight(1f))
                            Text(
                                margin.asRupiah() + "  ·  " + String.format(java.util.Locale.US, "%.1f", marginPct) + "%",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (margin >= 0) p.leaf else p.danger,
                            )
                        }
                    }
                }
            }
            if (existing != null) {
                Spacer(Modifier.height(12.dp))
                Text("RIWAYAT STOK", style = MaterialTheme.typography.labelSmall, color = p.muted, modifier = Modifier.padding(start = 4.dp, top = 6.dp))
                Spacer(Modifier.height(6.dp))
                val moves = remember(existing.id, vm.products) { vm.repo.stockMoves(existing.id, 8) }
                PaperCard(Modifier.fillMaxWidth()) {
                    if (moves.isEmpty()) {
                        Text("Belum ada pergerakan stok.", style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(14.dp))
                    } else {
                        moves.forEachIndexed { i, m ->
                            if (i > 0) DottedRule(Modifier.padding(horizontal = 14.dp))
                            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(m.type, style = MaterialTheme.typography.labelMedium, color = p.ink)
                                    Text(m.createdAt.asDate(), style = MaterialTheme.typography.labelSmall, color = p.muted)
                                }
                                Text(
                                    (if (m.delta >= 0) "+" else "") + m.delta.asQty() + " " + (existing.unit),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (m.delta >= 0) p.leaf else p.tomato,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                KaskuButton(
                    if (existing.active) "Arsipkan produk" else "Aktifkan lagi",
                    {
                        vm.repo.setProductActive(existing.id, !existing.active)
                        vm.refreshCatalog(); vm.back()
                    },
                    Modifier.fillMaxWidth(), tone = ButtonTone.Ghost,
                )
            }
            if (error != null) {
                Text(error!!, style = MaterialTheme.typography.bodySmall, color = p.danger, modifier = Modifier.padding(12.dp))
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}
