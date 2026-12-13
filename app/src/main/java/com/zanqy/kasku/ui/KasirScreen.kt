package com.zanqy.kasku.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ShoppingBag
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.Page
import com.zanqy.kasku.data.Product
import com.zanqy.kasku.data.Totals
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah
import com.zanqy.kasku.util.methodLabel

@Composable
fun KasirScreen(vm: AppViewModel, wide: Boolean) {
    val p = Kasku.palette
    var sheet by remember { mutableStateOf(false) }
    val totals = vm.totals()
    if (wide) {
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxHeight()) {
                KasirTop(vm)
                ProductArea(vm, wide = true, modifier = Modifier.weight(1f))
            }
            Box(Modifier.width(340.dp).fillMaxHeight().padding(start = 6.dp, end = 2.dp, bottom = 10.dp)) {
                CartPanel(vm, totals, onPay = { vm.navigate(Page.Checkout) }, onClose = null)
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            KasirTop(vm, compact = true)
            ProductArea(vm, wide = false, modifier = Modifier.weight(1f))
            AnimatedVisibility(visible = vm.cart.isNotEmpty()) {
                CartBar(vm, totals, onOpen = { sheet = true }, onPay = { vm.navigate(Page.Checkout) })
            }
        }
        if (sheet) {
            Dialog(
                onDismissRequest = { sheet = false },
                properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
            ) {
                Surface(Modifier.fillMaxSize(), color = p.bg) {
                    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Pesanan", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                            Spacer(Modifier.weight(1f))
                            Surface(onClick = { sheet = false }, shape = CircleShape, color = p.surface, border = BorderStroke(1.dp, p.line)) {
                                Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.Close, "Tutup", Modifier.size(18.dp), tint = p.ink)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        CartPanel(vm, vm.totals(), onPay = { sheet = false; vm.navigate(Page.Checkout) }, onClose = { sheet = false }, modifier = Modifier.weight(1f))
                    }
                }
            }
            BackHandler { sheet = false }
        }
    }
}

@Composable
private fun KasirTop(vm: AppViewModel, compact: Boolean = false) {
    val p = Kasku.palette
    Column(Modifier.fillMaxWidth().padding(horizontal = if (compact) 16.dp else 26.dp).padding(top = if (compact) 4.dp else 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Kasir", style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall, color = p.ink)
                Text(
                    if (vm.cart.isEmpty()) "Pilih produk untuk mulai."
                    else "${vm.cart.size} jenis · ${vm.totals().itemCount.asQty()} item",
                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                )
            }
            ShiftChip(vm) { vm.navigate(Page.Shift) }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("DINE_IN" to "Makan di tempat", "TAKEAWAY" to "Dibungkus", "DELIVERY" to "Diantar").forEach { (code, label) ->
                KaskuChip(label, vm.orderType == code) { vm.applyOrderType(code) }
            }
        }
    }
}

@Composable
private fun ShiftChip(vm: AppViewModel, onClick: () -> Unit) {
    val p = Kasku.palette
    val open = vm.activeShift != null
    Surface(onClick = onClick, shape = RoundedCornerShape(10.dp), color = if (open) p.leaf.copy(alpha = .1f) else p.marigold.copy(alpha = .2f)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(if (open) p.leaf else p.tomato))
            Spacer(Modifier.width(6.dp))
            Text(
                if (open) "Shift buka" else "Shift tutup",
                style = MaterialTheme.typography.labelMedium,
                color = if (open) p.leaf else if (p.isDark) p.marigold else Color(0xFF7A5200),
            )
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Outlined.Schedule, null, Modifier.size(13.dp), tint = if (open) p.leaf else p.muted)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductArea(vm: AppViewModel, wide: Boolean, modifier: Modifier = Modifier) {
    val p = Kasku.palette
    val filtered = remember(vm.products, vm.search, vm.selectedCategory) {
        vm.products.filter { prod ->
            (vm.selectedCategory == null || prod.categoryId == vm.selectedCategory) &&
                (vm.search.isBlank() || prod.name.contains(vm.search, ignoreCase = true) || prod.barcode?.contains(vm.search) == true)
        }
    }
    Column(modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = if (wide) 26.dp else 16.dp)) {
            KaskuSearch(vm.search, vm::applySearch, "Cari produk atau barcode...")
            Spacer(Modifier.height(10.dp))
            FlowRow(
                Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                KaskuChip("Semua", vm.selectedCategory == null, count = vm.products.size) { vm.setCategory(null) }
                vm.categories.filter { it.productCount > 0 }.forEach { cat ->
                    KaskuChip(cat.name, vm.selectedCategory == cat.id, count = cat.productCount) {
                        vm.setCategory(if (vm.selectedCategory == cat.id) null else cat.id)
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            EmptyState(
                if (vm.products.isEmpty()) "Belum ada produk." else "Tidak ada yang cocok.",
                if (vm.products.isEmpty()) "Tambahkan produk dulu supaya bisa mulai jualan." else "Coba kata kunci atau kategori lain.",
                icon = Icons.Outlined.Inventory2,
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(if (wide) 156.dp else 146.dp),
                state = rememberLazyGridState(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = if (wide) 26.dp else 16.dp, end = if (wide) 26.dp else 16.dp,
                    top = 10.dp, bottom = if (wide) 16.dp else 96.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.id }) { product ->
                    ProductTile(product, vm.cart.firstOrNull { it.product.id == product.id }?.qty ?: 0.0) {
                        vm.addToCart(product)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductTile(product: Product, inCart: Double, onClick: () -> Unit) {
    val p = Kasku.palette
    val haptic = LocalHapticFeedback.current
    val low = product.minStock > 0 && product.stock <= product.minStock
    Surface(
        onClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onClick() },
        shape = RoundedCornerShape(16.dp), color = p.surface, border = BorderStroke(1.dp, p.line),
        modifier = Modifier.fillMaxWidth().aspectRatio(1.02f),
    ) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).background(p.surfaceAlt), contentAlignment = Alignment.Center) {
                    Text(
                        product.name.take(1).uppercase(), fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.leaf,
                    )
                }
                Spacer(Modifier.weight(1f))
                if (inCart > 0) {
                    Surface(shape = CircleShape, color = p.tomato) {
                        Text(
                            inCart.asQty(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                } else if (low) {
                    StatusPill("menipis", StatusTone.Warn)
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                product.name, style = MaterialTheme.typography.titleSmall, color = p.ink,
                maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 17.sp,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                "${product.stock.asQty()} ${product.unit}",
                style = MaterialTheme.typography.labelSmall,
                color = if (low) p.danger else p.muted,
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    product.price.asRupiah(), fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.ink,
                    modifier = Modifier.weight(1f), maxLines = 1,
                )
                Box(
                    Modifier.size(22.dp).clip(CircleShape).background(p.leaf),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Outlined.Add, null, Modifier.size(14.dp), tint = p.onLeaf) }
            }
        }
    }
}

@Composable
fun CartPanel(
    vm: AppViewModel,
    totals: Totals,
    onPay: () -> Unit,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val p = Kasku.palette
    var showDiscount by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = p.surface,
        border = BorderStroke(1.dp, p.line),
    ) {
        Column(Modifier.fillMaxSize().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pesanan", style = MaterialTheme.typography.titleLarge, color = p.ink)
                if (vm.cart.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    StatusPill("${vm.cart.size}", StatusTone.Neutral)
                }
                Spacer(Modifier.weight(1f))
                if (vm.cart.isNotEmpty()) {
                    Surface(onClick = { vm.clearCart() }, shape = CircleShape, color = p.surfaceAlt) {
                        Icon(
                            Icons.Outlined.DeleteOutline, "Kosongkan", Modifier.padding(7.dp).size(16.dp),
                            tint = p.danger,
                        )
                    }
                }
                if (onClose != null) {
                    Spacer(Modifier.width(6.dp))
                    Surface(onClick = onClose, shape = CircleShape, color = p.surfaceAlt) {
                        Icon(Icons.Outlined.Close, "Tutup", Modifier.padding(7.dp).size(16.dp), tint = p.ink)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (vm.cart.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyState("Keranjang kosong.", "Ketuk produk untuk menambah.", icon = Icons.Outlined.ShoppingBag)
                }
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    items(vm.cart, key = { it.product.id }) { line ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    line.product.name, style = MaterialTheme.typography.titleSmall,
                                    color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${line.product.price.asRupiah()} · ${line.qty.asQty()} ${line.product.unit}",
                                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                                )
                            }
                            QtyStepper(line.qty, line.product.unit, compact = true) { vm.setQty(line.product.id, it) }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                (line.product.price * line.qty).toLong().asRupiah(),
                                style = MaterialTheme.typography.titleSmall, color = p.ink,
                            )
                        }
                    }
                }
            }
            DottedRule()
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null
                ) { showDiscount = true }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Diskon", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                Spacer(Modifier.weight(1f))
                Text(
                    if (vm.discountValue == 0L) "Tambah" else if (vm.discountPercent) "${vm.discountValue}%" else vm.discountValue.asRupiah(),
                    style = MaterialTheme.typography.titleSmall, color = if (vm.discountValue == 0L) p.leaf else p.tomato,
                )
            }
            SummaryLine("Subtotal", totals.subtotal)
            if (totals.discount > 0) SummaryLine("Diskon", -totals.discount, accent = p.tomato)
            if (totals.tax > 0) SummaryLine("Pajak (${vm.settings.taxPercent}%)", totals.tax)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("TOTAL", style = MaterialTheme.typography.labelSmall, color = p.muted, modifier = Modifier.padding(bottom = 4.dp))
                Spacer(Modifier.weight(1f))
                Text(
                    totals.total.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    fontSize = 26.sp, color = p.ink, letterSpacing = (-0.4).sp,
                )
            }
            Spacer(Modifier.height(10.dp))
            KaskuButton(
                if (vm.cart.isEmpty()) "Belum ada item" else "Bayar",
                onPay, Modifier.fillMaxWidth(), enabled = vm.cart.isNotEmpty(),
                icon = Icons.Outlined.PointOfSale,
            )
            if (vm.settings.requireShift && vm.activeShift == null && vm.cart.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Shift belum dibuka. Kamu tetap bisa bayar, tapi kas laci tidak terhitung.",
                    style = MaterialTheme.typography.labelSmall, color = p.tomato,
                )
            }
        }
    }
    if (showDiscount) {
        DiscountDialog(vm) { showDiscount = false }
    }
}

@Composable
private fun SummaryLine(label: String, amount: Long, accent: Color? = null) {
    val p = Kasku.palette
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = p.muted)
        Spacer(Modifier.weight(1f))
        Text(amount.asRupiah(), style = MaterialTheme.typography.bodySmall, color = accent ?: p.inkSoft)
    }
}

@Composable
private fun CartBar(vm: AppViewModel, totals: Totals, onOpen: () -> Unit, onPay: () -> Unit) {
    val p = Kasku.palette
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(18.dp)).background(p.ink)
            .clickable { onOpen() }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(30.dp).clip(CircleShape).background(p.tomato),
            contentAlignment = Alignment.Center,
        ) {
            Text(vm.totals().itemCount.asQty(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("${vm.cart.size} jenis pesanan", style = MaterialTheme.typography.labelMedium, color = if (p.isDark) p.bg else p.surface)
            Text(
                totals.total.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                fontSize = 17.sp, color = if (p.isDark) p.bg else p.surface,
            )
        }
        Surface(onClick = onPay, shape = RoundedCornerShape(10.dp), color = p.onLeaf) {
            Text(
                "BAYAR", style = MaterialTheme.typography.labelLarge,
                color = p.leafDeep, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun DiscountDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    val p = Kasku.palette
    var percent by remember { mutableStateOf(vm.discountPercent) }
    var text by remember { mutableStateOf(if (vm.discountValue == 0L) "" else vm.discountValue.toString()) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = p.bg) {
            Column(Modifier.padding(22.dp).width(320.dp)) {
                Text("Diskon pesanan", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text("Berlaku untuk total, bukan per item.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuChip("Rupiah", !percent) { percent = false }
                    KaskuChip("Persen", percent) { percent = true }
                }
                Spacer(Modifier.height(14.dp))
                KaskuField(text, { v -> text = v.filter { it.isDigit() }.take(9) }, if (percent) "Persen (%)" else "Nominal (Rp)",
                    placeholder = if (percent) "10" else "5000", keyboardType = KeyboardType.Number)
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Hapus", { vm.setDiscount(0, false); onDismiss() }, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Terapkan", {
                        vm.setDiscount(text.toLongOrNull() ?: 0L, percent); onDismiss()
                    }, Modifier.weight(1.3f))
                }
            }
        }
    }
}
