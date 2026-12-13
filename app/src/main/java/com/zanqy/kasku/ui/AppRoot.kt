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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
        Box(Modifier.weight(1f).fillMaxHeight()) {
            Column(Modifier.fillMaxSize()) {
                Box(
                    Modifier.fillMaxWidth().statusBarsPadding()
                        .then(if (wide) Modifier.navigationBarsPadding() else Modifier)
                ) {
                    AnimatedContent(
                        targetState = vm.page,
                        transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(90)) },
                        label = "page",
                    ) { page ->
                        Box(Modifier.padding(bottom = if (wide) 0.dp else 76.dp)) {
                            PageContent(vm, page, wide, roomy)
                        }
                    }
                }
            }
            if (!wide) {
                BottomBar(vm)
            }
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
        Page.Transactions -> TransactionsScreen(vm)
        is Page.TxnDetail -> TxnDetailScreen(vm)
        Page.Reports -> ReportsScreen(vm)
        Page.Customers -> CustomersScreen(vm)
        is Page.CustomerEditor -> CustomerEditorScreen(vm)
        Page.Stock -> StockScreen(vm)
        Page.Shift -> ShiftScreen(vm)
        Page.Settings -> SettingsScreen(vm)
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
    var more by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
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
                Box(Modifier.weight(1.1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            onClick = { vm.tab(Page.Kasir) },
                            shape = CircleShape, color = p.tomato,
                            modifier = Modifier.size(50.dp).offset(y = (-9).dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.PointOfSale, "Kasir", Modifier.size(22.dp), tint = Color(0xFFFFF6F1))
                            }
                        }
                        Text(
                            "Kasir", fontSize = 9.sp,
                            color = if (vm.page == Page.Kasir) p.tomato else p.muted, modifier = Modifier.offset(y = (-5).dp),
                        )
                    }
                }
                BottomItem(vm, Page.Transactions, "Riwayat", Icons.Outlined.ReceiptLong, Modifier.weight(1f))
                Column(
                    Modifier.weight(1f).clickable { more = true }.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Outlined.MoreHoriz, "Lainnya", Modifier.size(20.dp), tint = p.muted)
                    Text("Lain", fontSize = 9.sp, color = p.muted)
                }
            }
        }
    }
    if (more) {
        MoreSheet(vm) { more = false }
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

@Composable
private fun MoreSheet(vm: AppViewModel, onClose: () -> Unit) {
    val p = Kasku.palette
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .35f)).clickable { onClose() }, contentAlignment = Alignment.BottomCenter) {
            Surface(
                Modifier.fillMaxWidth().clickable { }, shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                color = p.bg,
            ) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp).navigationBarsPadding()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Menu lain", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                        Spacer(Modifier.weight(1f))
                        Surface(onClick = onClose, shape = CircleShape, color = p.surfaceAlt) {
                            Icon(Icons.Outlined.Close, "Tutup", Modifier.padding(7.dp).size(16.dp), tint = p.ink)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    val items = listOf(
                        Triple("Stok", Icons.Outlined.ShoppingBag, Page.Stock),
                        Triple("Laporan", Icons.Outlined.BarChart, Page.Reports),
                        Triple("Pelanggan", Icons.Outlined.People, Page.Customers),
                        Triple("Shift", Icons.Outlined.Schedule, Page.Shift),
                        Triple("Pengaturan", Icons.Outlined.Settings, Page.Settings),
                    )
                    items.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { (label, icon, page) ->
                                Surface(
                                    onClick = { onClose(); vm.tab(page) }, modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp), color = p.surface,
                                    border = BorderStroke(1.dp, p.line),
                                ) {
                                    Column(Modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(icon, label, Modifier.size(19.dp), tint = p.leaf)
                                        Spacer(Modifier.height(6.dp))
                                        Text(label, style = MaterialTheme.typography.labelMedium, color = p.ink)
                                    }
                                }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Kasku 1.0 · data lokal",
                        style = MaterialTheme.typography.labelSmall, color = p.muted,
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                    )
                }
            }
        }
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
