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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ReceiptLong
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
import com.zanqy.kasku.data.ModifierGroup
import com.zanqy.kasku.data.Product
import com.zanqy.kasku.data.ProductVariant
import com.zanqy.kasku.data.SelectedModifier
import com.zanqy.kasku.data.Totals
import com.zanqy.kasku.util.asDate
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah
import com.zanqy.kasku.util.asTime
import com.zanqy.kasku.util.orderTypeLabel

@Composable
fun KasirScreen(vm: AppViewModel, wide: Boolean) {
    val p = Kasku.palette
    var sheet by remember { mutableStateOf(false) }
    var productSheet by remember { mutableStateOf<Product?>(null) }
    var openBills by remember { mutableStateOf(false) }
    var saveOrder by remember { mutableStateOf(false) }
    val totals = vm.totals()

    if (wide) {
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxHeight()) {
                KasirTop(vm, onOpenBills = { openBills = true })
                ProductArea(vm, wide = true, modifier = Modifier.weight(1f), onProduct = { productSheet = it })
            }
            Box(Modifier.width(340.dp).fillMaxHeight().padding(start = 6.dp, end = 2.dp, bottom = 10.dp)) {
                CartPanel(
                    vm, totals,
                    onPay = { vm.navigate(Page.Checkout) },
                    onSave = { saveOrder = true },
                    onPreorder = { vm.navigate(Page.PreorderForm) },
                    onClose = null,
                )
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            KasirTop(vm, compact = true, onOpenBills = { openBills = true })
            ProductArea(vm, wide = false, modifier = Modifier.weight(1f), onProduct = { productSheet = it })
            AnimatedVisibility(visible = vm.cart.isNotEmpty()) {
                CartBar(
                    vm, totals,
                    onOpen = { sheet = true },
                    onSave = { saveOrder = true },
                    onPay = { vm.navigate(Page.Checkout) },
                )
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
                        CartPanel(
                            vm, vm.totals(),
                            onPay = { sheet = false; vm.navigate(Page.Checkout) },
                            onSave = { sheet = false; saveOrder = true },
                            onPreorder = { sheet = false; vm.navigate(Page.PreorderForm) },
                            onClose = { sheet = false },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            BackHandler { sheet = false }
        }
    }

    productSheet?.let { product ->
        ProductSheet(vm, product, onClose = { productSheet = null })
    }
    if (openBills) {
        OpenOrdersDialog(vm, onClose = { openBills = false }, onPay = {
            openBills = false
            vm.navigate(Page.Checkout)
        })
    }
    if (saveOrder) {
        SaveOrderDialog(vm, onClose = { saveOrder = false })
    }
}

@Composable
private fun KasirTop(vm: AppViewModel, compact: Boolean = false, onOpenBills: () -> Unit) {
    val p = Kasku.palette
    Column(Modifier.fillMaxWidth().padding(horizontal = if (compact) 16.dp else 26.dp).padding(top = if (compact) 4.dp else 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Kasir", style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall, color = p.ink)
                Text(
                    if (vm.cart.isEmpty()) "Pilih produk untuk mulai."
                    else "${vm.cart.size} jenis · ${vm.totals().itemCount.asQty()} item" +
                        if (vm.openOrderId != null) " · open bill" else "",
                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (vm.openOrders.isNotEmpty()) {
                    Surface(onClick = onOpenBills, shape = RoundedCornerShape(10.dp), color = p.tomato.copy(alpha = .12f)) {
                        Row(Modifier.padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ReceiptLong, null, Modifier.size(13.dp), tint = p.tomato)
                            Spacer(Modifier.width(4.dp))
                            Text("${vm.openOrders.size}", style = MaterialTheme.typography.labelMedium, color = p.tomato)
                        }
                    }
                }
                ShiftChip(vm) { vm.navigate(Page.Shift) }
            }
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
private fun ProductArea(vm: AppViewModel, wide: Boolean, modifier: Modifier = Modifier, onProduct: (Product) -> Unit) {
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
                    val inCart = vm.cart.filter { it.product.id == product.id }.sumOf { it.qty }
                    ProductTile(product, inCart, vm.unitPrice(product)) { onProduct(product) }
                }
            }
        }
    }
}

@Composable
private fun ProductTile(product: Product, inCart: Double, price: Long, onClick: () -> Unit) {
    val p = Kasku.palette
    val haptic = LocalHapticFeedback.current
    val low = product.trackStock && product.minStock > 0 && product.stock <= product.minStock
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
            if (product.hasModifiers) {
                Text("ADD ON", style = MaterialTheme.typography.labelSmall, color = p.tomato, fontSize = 8.sp)
            }
            Text(
                product.name, style = MaterialTheme.typography.titleSmall, color = p.ink,
                maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 17.sp,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                if (product.trackStock) "${product.stock.asQty()} ${product.unit}" else "Unlimited",
                style = MaterialTheme.typography.labelSmall,
                color = if (low) p.danger else p.muted,
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    price.asRupiah(), fontFamily = FontFamily.Serif,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartPanel(
    vm: AppViewModel,
    totals: Totals,
    onPay: () -> Unit,
    onSave: () -> Unit,
    onPreorder: () -> Unit = {},
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val p = Kasku.palette
    var showDiscount by remember { mutableStateOf(false) }
    var editLineId by remember { mutableStateOf<Long?>(null) }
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
                if (vm.openOrderId != null) {
                    Spacer(Modifier.width(6.dp))
                    StatusPill("open bill", StatusTone.Warn)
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
                    items(vm.cart, key = { it.lineId }) { line ->
                        val unit = (line.variantPrice ?: vm.unitPrice(line.product)) + line.modifiers.sumOf { it.price }
                        val gross = unit * line.qty
                        val net = (gross - line.discount).coerceAtLeast(0.0).toLong()
                        Column(
                            Modifier.fillMaxWidth().clickable { editLineId = line.lineId }.padding(vertical = 7.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        line.product.name, style = MaterialTheme.typography.titleSmall,
                                        color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    )
                                    if (!line.variantName.isNullOrBlank()) {
                                        Text("Varian: ${line.variantName}", style = MaterialTheme.typography.labelSmall, color = p.leaf)
                                    }
                                    if (line.modifiers.isNotEmpty()) {
                                        Text(
                                            line.modifiers.joinToString(" · ") { it.optionName },
                                            style = MaterialTheme.typography.labelSmall, color = p.leaf, maxLines = 2,
                                        )
                                    }
                                    Text(
                                        "${unit.asRupiah()} × ${line.qty.asQty()}",
                                        style = MaterialTheme.typography.labelSmall, color = p.muted,
                                    )
                                    if (line.discount > 0) {
                                        Text("Diskon -${line.discount.asRupiah()}", style = MaterialTheme.typography.labelSmall, color = p.tomato)
                                    }
                                    if (line.note.isNotBlank()) {
                                        Text("Catatan: ${line.note}", style = MaterialTheme.typography.labelSmall, color = p.muted, maxLines = 2)
                                    }
                                }
                                QtyStepper(line.qty, "", compact = true) {
                                    vm.updateLine(line.lineId, it, line.discount, line.note)
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(net.asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.ink)
                            }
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
                Text("Diskon pesanan", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                Spacer(Modifier.weight(1f))
                Text(
                    if (vm.discountValue == 0L) "Tambah" else if (vm.discountPercent) "${vm.discountValue}%" else vm.discountValue.asRupiah(),
                    style = MaterialTheme.typography.titleSmall, color = if (vm.discountValue == 0L) p.leaf else p.tomato,
                )
            }
            SummaryLine("Subtotal", totals.subtotal)
            if (totals.itemDiscount > 0) SummaryLine("Diskon item", -totals.itemDiscount, accent = p.tomato)
            val orderDisc = totals.discount - totals.itemDiscount
            if (orderDisc > 0) SummaryLine("Diskon pesanan", -orderDisc, accent = p.tomato)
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KaskuButton(
                    "Simpan", onSave, Modifier.weight(1f), enabled = vm.cart.isNotEmpty(),
                    tone = ButtonTone.Soft,
                )
                KaskuButton(
                    "Bayar", onPay, Modifier.weight(1.25f), enabled = vm.cart.isNotEmpty(),
                    icon = Icons.Outlined.PointOfSale,
                )
            }
            Spacer(Modifier.height(6.dp))
            KaskuButton(
                "Pre-order", onPreorder, Modifier.fillMaxWidth(),
                enabled = vm.cart.isNotEmpty() && vm.openOrderId == null,
                tone = ButtonTone.Ghost,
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
    val editing = vm.cart.firstOrNull { it.lineId == editLineId }
    if (editing != null) {
        LineDialog(vm, editing) { editLineId = null }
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
private fun CartBar(vm: AppViewModel, totals: Totals, onOpen: () -> Unit, onSave: () -> Unit, onPay: () -> Unit) {
    val p = Kasku.palette
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(18.dp)).background(p.ink)
            .clickable { onOpen() }.padding(horizontal = 14.dp, vertical = 10.dp),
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
        Surface(onClick = onSave, shape = RoundedCornerShape(10.dp), color = p.surfaceAlt) {
            Text(
                "SIMPAN", style = MaterialTheme.typography.labelMedium,
                color = p.ink, modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
            )
        }
        Spacer(Modifier.width(7.dp))
        Surface(onClick = onPay, shape = RoundedCornerShape(10.dp), color = p.onLeaf) {
            Text(
                "BAYAR", style = MaterialTheme.typography.labelLarge,
                color = p.leafDeep, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
            Column(Modifier.padding(22.dp).width(320.dp).imePadding()) {
                Text("Diskon pesanan", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text("Dihitung setelah diskon per item.", style = MaterialTheme.typography.bodySmall, color = p.muted)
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

@Composable
private fun LineDialog(vm: AppViewModel, line: com.zanqy.kasku.data.CartLine, onClose: () -> Unit) {
    val p = Kasku.palette
    val unit = (line.variantPrice ?: vm.unitPrice(line.product)) + line.modifiers.sumOf { it.price }
    val gross = unit * line.qty
    var qty by remember(line.lineId) { mutableStateOf(line.qty) }
    var disc by remember(line.lineId) { mutableStateOf(if (line.discount > 0) line.discount.toString() else "") }
    var note by remember(line.lineId) { mutableStateOf(line.note) }
    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(22.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(340.dp).imePadding().verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ubah item", style = MaterialTheme.typography.headlineSmall, color = p.ink, modifier = Modifier.weight(1f))
                    StatusPill(unit.asRupiah(), StatusTone.Neutral)
                }
                Text(line.product.name, style = MaterialTheme.typography.titleSmall, color = p.muted)
                if (!line.variantName.isNullOrBlank()) {
                    Text("Varian: ${line.variantName}", style = MaterialTheme.typography.labelSmall, color = p.leaf)
                }
                if (line.modifiers.isNotEmpty()) {
                    Text(line.modifiers.joinToString(" · ") { it.optionName }, style = MaterialTheme.typography.labelSmall, color = p.leaf)
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("JUMLAH", style = MaterialTheme.typography.labelSmall, color = p.muted)
                        Text("Subtotal ${(unit * qty).toLong().asRupiah()}", style = MaterialTheme.typography.bodySmall, color = p.ink)
                    }
                    QtyStepper(qty, line.product.unit) { qty = it.coerceAtLeast(1.0) }
                }
                Spacer(Modifier.height(14.dp))
                KaskuField(disc, { v -> disc = v.filter { it.isDigit() }.take(9) }, "Diskon item (Rp)", placeholder = "0", keyboardType = KeyboardType.Number)
                Spacer(Modifier.height(10.dp))
                KaskuField(note, { note = it }, "Catatan item", placeholder = "Contoh: tanpa sambal")
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Hapus", { vm.removeLine(line.lineId); onClose() }, Modifier.weight(1f), tone = ButtonTone.Tomato)
                    KaskuButton("Simpan", {
                        vm.updateLine(line.lineId, qty, disc.toLongOrNull() ?: 0L, note); onClose()
                    }, Modifier.weight(1.2f))
                }
            }
        }
    }
}

@Composable
private fun ProductSheet(vm: AppViewModel, product: Product, onClose: () -> Unit) {
    val p = Kasku.palette
    val groups = remember(product.id, vm.modifierGroups) {
        if (product.hasModifiers) vm.modifiersFor(product.id) else emptyList()
    }
    val variants = remember(product.id, vm.modifierGroups) {
        if (product.hasVariants) vm.repo.variants(product.id).filter { it.active } else emptyList()
    }
    var variantId by remember(product.id) { mutableStateOf<Long?>(null) }
    val chosenVariant = variants.firstOrNull { it.id == variantId }
    var qty by remember(product.id) { mutableStateOf(1.0) }
    var note by remember(product.id) { mutableStateOf("") }
    var picked by remember(product.id) { mutableStateOf<Map<Long, Set<Long>>>(emptyMap()) }

    fun toggle(g: ModifierGroup, optId: Long) {
        val cur = picked[g.id] ?: emptySet()
        val next = if (g.multi) {
            if (optId in cur) cur - optId
            else if (g.maxSelect > 0 && cur.size >= g.maxSelect) cur else cur + optId
        } else {
            if (optId in cur && !g.required) emptySet() else setOf(optId)
        }
        picked = picked + (g.id to next)
    }

    val selected: List<SelectedModifier> = groups.flatMap { g ->
        val ids = picked[g.id] ?: emptySet()
        g.options.filter { it.id in ids }.map { SelectedModifier(g.id, g.name, it.id, it.name, it.price) }
    }
    val valid = groups.all { g ->
        val count = (picked[g.id] ?: emptySet()).size
        if (g.required) count >= maxOf(1, g.minSelect) else count >= g.minSelect
    } && (variants.isEmpty() || chosenVariant != null)
    val base = chosenVariant?.price ?: vm.unitPrice(product)
    val unit = base + selected.sumOf { it.price }
    val subtotal = unit * qty

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .45f)).clickable { onClose() }, contentAlignment = Alignment.BottomCenter) {
            Surface(
                Modifier.widthIn(max = 560.dp).fillMaxWidth().fillMaxHeight(0.92f).clickable { },
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), color = p.bg,
            ) {
                Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
                    Column(Modifier.padding(horizontal = 18.dp).padding(top = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(product.name, style = MaterialTheme.typography.headlineSmall, color = p.ink)
                                val stockQty = chosenVariant?.stock ?: product.stock
                                Text(
                                    orderTypeLabel(vm.orderType) + " · " + base.asRupiah() +
                                        if (!product.trackStock) " · tanpa stok" else " · stok ${stockQty.asQty()} ${product.unit}",
                                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                                )
                            }
                            Surface(onClick = onClose, shape = CircleShape, color = p.surfaceAlt) {
                                Icon(Icons.Outlined.Close, "Tutup", Modifier.padding(7.dp).size(17.dp), tint = p.ink)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("JUMLAH", style = MaterialTheme.typography.labelSmall, color = p.muted)
                                Text(if (qty <= 1.0) "1 item" else "${qty.asQty()} item", style = MaterialTheme.typography.titleSmall, color = p.ink)
                            }
                            QtyStepper(qty, product.unit) { qty = it.coerceAtLeast(1.0) }
                        }
                    }
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp)
                    ) {
                        if (variants.isNotEmpty()) {
                            Spacer(Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("VARIAN", style = MaterialTheme.typography.labelSmall, color = p.ink, modifier = Modifier.weight(1f))
                                StatusPill("Wajib", StatusTone.Warn)
                            }
                            Spacer(Modifier.height(6.dp))
                            Surface(shape = RoundedCornerShape(14.dp), color = p.surface, border = BorderStroke(1.dp, p.line)) {
                                Column(Modifier.fillMaxWidth()) {
                                    variants.forEachIndexed { i, v ->
                                        if (i > 0) DottedRule(Modifier.padding(horizontal = 12.dp))
                                        val on = v.id == variantId
                                        Row(
                                            Modifier.fillMaxWidth().clickable { variantId = v.id }.padding(horizontal = 12.dp, vertical = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                Modifier.size(18.dp).clip(CircleShape).background(if (on) p.leaf else p.surfaceAlt),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (on) Text("✓", color = p.onLeaf, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(v.name, style = MaterialTheme.typography.bodyMedium, color = p.ink)
                                                Text("Stok ${v.stock.asQty()} ${product.unit}", style = MaterialTheme.typography.labelSmall, color = p.muted)
                                            }
                                            Text(v.price.asRupiah(), style = MaterialTheme.typography.labelMedium, color = p.leaf)
                                        }
                                    }
                                }
                            }
                        }
                        groups.forEach { g ->
                            Spacer(Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(g.name.uppercase(), style = MaterialTheme.typography.labelSmall, color = p.ink, modifier = Modifier.weight(1f))
                                StatusPill(
                                    if (g.required) "Wajib" else if (g.multi) "Multi pilih" else "Pilih 1",
                                    if (g.required) StatusTone.Warn else StatusTone.Neutral,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Surface(shape = RoundedCornerShape(14.dp), color = p.surface, border = BorderStroke(1.dp, p.line)) {
                                Column(Modifier.fillMaxWidth()) {
                                    g.options.forEachIndexed { i, opt ->
                                        if (i > 0) DottedRule(Modifier.padding(horizontal = 12.dp))
                                        val on = opt.id in (picked[g.id] ?: emptySet())
                                        Row(
                                            Modifier.fillMaxWidth().clickable { toggle(g, opt.id) }.padding(horizontal = 12.dp, vertical = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                Modifier.size(18.dp).clip(CircleShape).background(if (on) p.leaf else p.surfaceAlt),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (on) Text("✓", color = p.onLeaf, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Text(opt.name, style = MaterialTheme.typography.bodyMedium, color = p.ink, modifier = Modifier.weight(1f))
                                            if (opt.price > 0) Text("+${opt.price.asRupiah()}", style = MaterialTheme.typography.labelMedium, color = p.leaf)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        KaskuField(note, { note = it }, "Catatan item (opsional)", placeholder = "Contoh: tanpa sambal")
                        Spacer(Modifier.height(16.dp))
                    }
                    Surface(color = p.bg, shadowElevation = 8.dp) {
                        Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("SUBTOTAL", style = MaterialTheme.typography.labelSmall, color = p.muted)
                                    Text(
                                        subtotal.toLong().asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp, color = p.ink,
                                    )
                                }
                                KaskuButton("Batal", onClose, Modifier.weight(0.9f), tone = ButtonTone.Ghost)
                                Spacer(Modifier.width(8.dp))
                                KaskuButton(
                                    "Tambah", {
                                        vm.addLine(product, qty, selected, 0L, note, chosenVariant); onClose()
                                    }, Modifier.weight(1.1f), enabled = valid && qty > 0,
                                    icon = Icons.Outlined.Add,
                                )
                            }
                            if (!valid) {
                                Text(
                                    "Lengkapi dulu pilihan yang wajib.",
                                    style = MaterialTheme.typography.labelSmall, color = p.tomato,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SaveOrderDialog(vm: AppViewModel, onClose: () -> Unit) {
    val p = Kasku.palette
    var table by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(22.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(330.dp).imePadding().verticalScroll(rememberScrollState())) {
                Text("Simpan pesanan", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text("Disimpan sebagai open bill. Keranjang dikosongkan dan bisa dibuka lagi nanti.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.height(14.dp))
                KaskuField(table, { table = it }, "Nomor meja (opsional)", placeholder = "Contoh: 5 / VIP-A")
                Spacer(Modifier.height(10.dp))
                KaskuField(note, { note = it }, "Catatan pesanan (opsional)", placeholder = "Contoh: antar ke meja outdoor")
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onClose, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Simpan", {
                        if (vm.holdOrder(null, table, note)) onClose()
                    }, Modifier.weight(1.2f))
                }
            }
        }
    }
}

@Composable
private fun OpenOrdersDialog(vm: AppViewModel, onClose: () -> Unit, onPay: () -> Unit) {
    val p = Kasku.palette
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .42f)).clickable { onClose() }, contentAlignment = Alignment.BottomCenter) {
            Surface(
                Modifier.fillMaxWidth().clickable { }.imePadding(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), color = p.bg,
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Pesanan Terbuka", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                            Text(
                                "${vm.openOrders.size} pesanan aktif · memuat akan mengganti keranjang saat ini",
                                style = MaterialTheme.typography.bodySmall, color = p.muted,
                            )
                        }
                        Surface(onClick = onClose, shape = CircleShape, color = p.surfaceAlt) {
                            Icon(Icons.Outlined.Close, "Tutup", Modifier.padding(7.dp).size(17.dp), tint = p.ink)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (vm.openOrders.isEmpty()) {
                        EmptyState("Belum ada open bill.", "Tekan Simpan pada keranjang untuk membuat pesanan terbuka.", icon = Icons.Outlined.ReceiptLong)
                    } else {
                        Column(Modifier.height(420.dp).verticalScroll(rememberScrollState())) {
                            vm.openOrders.forEach { order ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp), color = p.surface, border = BorderStroke(1.dp, p.line),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                ) {
                                    Column(Modifier.padding(13.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(order.code, style = MaterialTheme.typography.titleMedium, color = p.ink)
                                            Spacer(Modifier.width(8.dp))
                                            if (order.tableNo != null) StatusPill("Meja ${order.tableNo}", StatusTone.Neutral)
                                            Spacer(Modifier.weight(1f))
                                            Text(order.updatedAt.asTime(), style = MaterialTheme.typography.labelSmall, color = p.muted)
                                        }
                                        Text(
                                            listOfNotNull(order.customerName ?: "Pelanggan umum", "${order.itemCount.asQty()} item", orderTypeLabel(order.orderType)).joinToString(" · "),
                                            style = MaterialTheme.typography.bodySmall, color = p.muted,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        order.lines.take(4).forEach { line ->
                                            Text(
                                                "${line.qty.asQty()} × ${line.product.name}" +
                                                    if (line.modifiers.isNotEmpty()) " (${line.modifiers.joinToString(", ") { it.optionName }})" else "",
                                                style = MaterialTheme.typography.labelSmall, color = p.inkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        if (order.lines.size > 4) Text("+${order.lines.size - 4} item lain", style = MaterialTheme.typography.labelSmall, color = p.muted)
                                        Spacer(Modifier.height(6.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(order.total.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.ink)
                                            Spacer(Modifier.weight(1f))
                                            Surface(onClick = { vm.cancelOpenOrder(order.id) }, shape = RoundedCornerShape(9.dp), color = p.tomato.copy(alpha = .1f)) {
                                                Text("Batalkan", style = MaterialTheme.typography.labelMedium, color = p.tomato, modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp))
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Surface(onClick = { vm.loadOpenOrder(order.id); onClose() }, shape = RoundedCornerShape(9.dp), color = p.surfaceAlt) {
                                                Text("Tambah", style = MaterialTheme.typography.labelMedium, color = p.ink, modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp))
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Surface(onClick = { if (vm.loadOpenOrder(order.id)) onPay() }, shape = RoundedCornerShape(9.dp), color = p.leaf) {
                                                Text("Bayar", style = MaterialTheme.typography.labelMedium, color = p.onLeaf, modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
