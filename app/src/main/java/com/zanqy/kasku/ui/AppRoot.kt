package com.zanqy.kasku.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Upload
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.Page
import kotlinx.coroutines.delay

@Composable
fun AppRoot(vm: AppViewModel) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Kasku.palette.bg)) {
        val wide = maxWidth >= 600.dp
        when {
            !vm.setupDone -> SetupScreen(vm)
            vm.user == null -> LoginScreen(vm)
            else -> MainShell(vm, wide, maxWidth >= 900.dp)
        }
        Snackbar(vm)
    }
}

@Composable
private fun MainShell(vm: AppViewModel, wide: Boolean, roomy: Boolean) {
    val p = Kasku.palette
    SystemBars(darkIcons = !p.isDark, statusColor = Color.Transparent)
    BackHandler(enabled = !(vm.page == Page.Home && vm.backStack.size == 1)) {
        if (vm.backStack.size > 1) vm.back() else vm.tab(Page.Home)
    }
    Row(Modifier.fillMaxSize()) {
        if (wide) Rail(vm)
        Column(Modifier.weight(1f).fillMaxHeight()) {
            val rootPage = vm.page == Page.Home || vm.page == Page.Kasir || vm.page == Page.Products ||
                vm.page == Page.Stock || vm.page == Page.Transactions || vm.page == Page.Reports ||
                vm.page == Page.Customers || vm.page == Page.Shift || vm.page == Page.Settings ||
                vm.page == Page.More
            Box(
                Modifier.weight(1f).fillMaxWidth().statusBarsPadding()
                    .then(if (wide || !rootPage) Modifier.navigationBarsPadding() else Modifier)
            ) {
                AnimatedContent(
                    targetState = vm.page,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(90)) },
                    label = "page",
                ) { page ->
                    Box(Modifier.fillMaxSize()) {
                        PageContent(vm, page, wide, roomy)
                    }
                }
            }
            if (!wide && rootPage) BottomBar(vm)
        }
    }
}

@Composable
private fun PageContent(vm: AppViewModel, page: Page, wide: Boolean, roomy: Boolean) {
    when (page) {
        Page.Home -> HomeScreen(vm, wide)
        Page.Kasir -> KasirScreen(vm, roomy)
        Page.Products -> ProductsScreen(vm)
        is Page.ProductEditor -> ProductEditorScreen(vm)
        Page.Checkout -> CheckoutScreen(vm, roomy)
        is Page.Receipt -> ReceiptScreen(vm)
        is Page.Variants -> VariantsScreen(vm, page.productId)
        Page.Purchases -> PurchasesScreen(vm)
        Page.PurchaseForm -> PurchaseFormScreen(vm)
        Page.Transactions -> TransactionsScreen(vm)
        is Page.TxnDetail -> TxnDetailScreen(vm)
        Page.Reports -> ReportsScreen(vm)
        Page.ReportsPro -> ReportsProScreen(vm)
        Page.Customers -> CustomersScreen(vm)
        is Page.CustomerEditor -> CustomerEditorScreen(vm)
        Page.Stock -> StockScreen(vm)
        Page.StockAdd -> StockAddScreen(vm)
        Page.Shift -> ShiftScreen(vm)
        Page.Settings -> SettingsScreen(vm)
        Page.ReceiptSettings -> ReceiptSettingsScreen(vm)
        Page.Payments -> PaymentsScreen(vm)
        Page.Expenses -> ExpensesScreen(vm)
        Page.Reservations -> ReservationsScreen(vm)
        Page.PreorderForm -> PreorderFormScreen(vm)
        Page.Preorders -> PreordersScreen(vm)
        Page.More -> MoreScreen(vm)
        Page.ImportData -> ImportScreen(vm)
    }
}

private data class NavItem(val page: Page, val label: String, val icon: ImageVector)

private val railItems = listOf(
    NavItem(Page.Home, "Beranda", Icons.Outlined.Home),
    NavItem(Page.Kasir, "Kasir", Icons.Outlined.PointOfSale),
    NavItem(Page.Products, "Produk", Icons.Outlined.Inventory2),
    NavItem(Page.Stock, "Stok", Icons.Outlined.ShoppingBag),
    NavItem(Page.Transactions, "Riwayat", Icons.Outlined.ReceiptLong),
    NavItem(Page.Reports, "Laporan", Icons.Outlined.BarChart),
    NavItem(Page.Customers, "Pelanggan", Icons.Outlined.People),
    NavItem(Page.Settings, "Atur", Icons.Outlined.Settings),
    NavItem(Page.More, "Lain", Icons.Outlined.MoreHoriz),
)

@Composable
private fun Rail(vm: AppViewModel) {
    val p = Kasku.palette
    val bg = if (p.isDark) p.surface else p.ink
    val fg = if (p.isDark) p.ink else p.onLeaf
    Column(
        Modifier.width(92.dp).fillMaxHeight().background(bg).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrandMark(40.dp, onLeaf = false)
        Spacer(Modifier.height(18.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            railItems.forEach { item ->
                val active = vm.page == item.page
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) p.onLeaf else Color.Transparent)
                        .clickable { vm.tab(item.page) }
                        .padding(vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        item.icon, item.label, Modifier.size(19.dp),
                        tint = if (active) (if (p.isDark) p.leafDeep else p.ink) else fg.copy(alpha = .6f),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        item.label, fontSize = 9.sp, fontFamily = FontFamily.SansSerif,
                        color = if (active) (if (p.isDark) p.leafDeep else p.ink) else fg.copy(alpha = .6f),
                        maxLines = 1,
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(if (vm.activeShift != null) Color(0xFF7BD8A8) else p.tomato))
            Spacer(Modifier.height(6.dp))
            Avatar(vm.user?.name ?: "K", 34.dp)
            Spacer(Modifier.height(4.dp))
            Text(
                vm.user?.name?.split(" ")?.firstOrNull() ?: "",
                fontSize = 9.sp, color = fg.copy(alpha = .55f), maxLines = 1,
            )
        }
    }
}

@Composable
private fun BottomBar(vm: AppViewModel) {
    val p = Kasku.palette
    Surface(
        color = p.surface,
        border = BorderStroke(1.dp, p.line),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomItem(vm, Page.Home, "Beranda", Icons.Outlined.Home, Modifier.weight(1f))
            BottomItem(vm, Page.Products, "Produk", Icons.Outlined.Inventory2, Modifier.weight(1f))
            Column(
                Modifier.weight(1.1f).clip(RoundedCornerShape(14.dp))
                    .clickable { vm.tab(Page.Kasir) }.padding(vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(shape = CircleShape, color = p.tomato, modifier = Modifier.size(46.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.PointOfSale, "Kasir", Modifier.size(22.dp), tint = Color(0xFFFFF6F1))
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    "Kasir", fontSize = 9.sp,
                    color = if (vm.page == Page.Kasir) p.tomato else p.muted,
                )
            }
            BottomItem(vm, Page.Transactions, "Riwayat", Icons.Outlined.ReceiptLong, Modifier.weight(1f))
            BottomItem(vm, Page.More, "Lain", Icons.Outlined.MoreHoriz, Modifier.weight(1f))
        }
    }
}

@Composable
private fun BottomItem(vm: AppViewModel, page: Page, label: String, icon: ImageVector, modifier: Modifier) {
    val p = Kasku.palette
    val active = vm.page == page
    Column(modifier.clickable { vm.tab(page) }.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, label, Modifier.size(20.dp), tint = if (active) p.leaf else p.muted)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 9.sp, color = if (active) p.leaf else p.muted)
    }
}

private data class MoreEntry(val label: String, val desc: String, val icon: ImageVector, val page: Page, val detail: Boolean = false)

private val moreEntries = listOf(
    MoreEntry("Stok", "Opname & pergerakan", Icons.Outlined.ShoppingBag, Page.Stock),
    MoreEntry("Laporan", "Pendapatan & laba", Icons.Outlined.BarChart, Page.Reports),
    MoreEntry("Pelanggan", "Bon & kontak", Icons.Outlined.People, Page.Customers),
    MoreEntry("Shift", "Kas masuk & tutup", Icons.Outlined.Schedule, Page.Shift),
    MoreEntry("Pengaturan", "Toko, pajak, data", Icons.Outlined.Settings, Page.Settings),
    MoreEntry("Struk", "Logo, footer, 58/80mm", Icons.Outlined.ReceiptLong, Page.ReceiptSettings, detail = true),
    MoreEntry("Pembayaran", "Metode aktif", Icons.Outlined.PointOfSale, Page.Payments, detail = true),
    MoreEntry("Pengeluaran", "Kas keluar & shift", Icons.Outlined.ShoppingBag, Page.Expenses, detail = true),
    MoreEntry("Reservasi", "Tamu & meja", Icons.Outlined.Schedule, Page.Reservations, detail = true),
    MoreEntry("Laporan Pro", "Laba rugi, pajak, add-on", Icons.Outlined.BarChart, Page.ReportsPro, detail = true),
    MoreEntry("Pre-order", "Pesanan ambil", Icons.Outlined.Schedule, Page.Preorders, detail = true),
    MoreEntry("Pembelian", "Stok masuk & batch", Icons.Outlined.ShoppingBag, Page.Purchases, detail = true),
    MoreEntry("Impor", "Produk & pelanggan", Icons.Outlined.Upload, Page.ImportData, detail = true),
)

@Composable
private fun MoreScreen(vm: AppViewModel) {
    val p = Kasku.palette
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
    ) {
        TopBar("Menu lain", subtitle = "Yang nggak muat di bar bawah")
        Spacer(Modifier.height(6.dp))
        moreEntries.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { entry ->
                    Surface(
                        onClick = { if (entry.detail) vm.navigate(entry.page) else vm.tab(entry.page) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp), color = p.surface,
                        border = BorderStroke(1.dp, p.line),
                    ) {
                        Column(Modifier.padding(15.dp)) {
                            Surface(shape = CircleShape, color = p.surfaceAlt, modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(entry.icon, entry.label, Modifier.size(18.dp), tint = p.leaf)
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(entry.label, style = MaterialTheme.typography.titleMedium, color = p.ink)
                            Spacer(Modifier.height(2.dp))
                            Text(entry.desc, style = MaterialTheme.typography.bodySmall, color = p.muted)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(6.dp))
        Surface(shape = RoundedCornerShape(18.dp), color = p.ink, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("DATA LOKAL", style = MaterialTheme.typography.labelSmall, color = p.leaf)
                Spacer(Modifier.height(6.dp))
                Text("Semua catatan di HP ini.", style = MaterialTheme.typography.titleLarge, color = p.onLeaf)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tidak ada cloud, tidak ada akun. Backup rutin biar aman kalau HP hilang.",
                    style = MaterialTheme.typography.bodySmall, color = p.onLeaf.copy(alpha = .65f),
                )
                Spacer(Modifier.height(14.dp))
                Surface(
                    onClick = { vm.tab(Page.Settings) },
                    shape = RoundedCornerShape(10.dp), color = p.leaf,
                ) {
                    Text(
                        "Atur & backup",
                        style = MaterialTheme.typography.labelLarge, color = p.onLeaf,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Kasku 1.4.0 · data lokal",
            style = MaterialTheme.typography.labelSmall, color = p.muted,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Snackbar(vm: AppViewModel) {
    val p = Kasku.palette
    val msg = vm.message
    LaunchedEffect(msg) {
        if (msg != null) {
            delay(2600)
            vm.clearMessage()
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = msg != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.padding(bottom = 104.dp),
        ) {
            Surface(shape = RoundedCornerShape(12.dp), color = p.ink, modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    msg ?: "", style = MaterialTheme.typography.bodySmall,
                    color = if (p.isDark) p.bg else p.surface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                )
            }
        }
    }
}
