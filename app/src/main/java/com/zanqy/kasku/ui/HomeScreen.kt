package com.zanqy.kasku.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.Page
import com.zanqy.kasku.data.DashboardData
import com.zanqy.kasku.util.asDate
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah
import com.zanqy.kasku.util.greeting

@Composable
fun HomeScreen(vm: AppViewModel, wide: Boolean) {
    val p = Kasku.palette
    val d = vm.dashboard
    LaunchedEffect(vm.page) { if (vm.page == Page.Home) vm.refreshAll() }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = if (wide) 32.dp else 18.dp)
            .padding(top = 10.dp, bottom = 30.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(vm.settings.storeName.uppercase(), style = MaterialTheme.typography.labelSmall, color = p.muted)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${greeting()}, ${vm.user?.name?.trim()?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() } ?: "kamu"}.",
                    style = MaterialTheme.typography.headlineMedium, color = p.ink,
                )
                Text(
                    System.currentTimeMillis().asDate("EEEE, d MMMM yyyy"),
                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                )
            }
            Avatar(vm.user?.name ?: "Kasku", 42.dp)
        }

        Spacer(Modifier.height(18.dp))
        RevenueCard(d, onReport = { vm.navigate(Page.Reports) })

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickCard(
                "Kasir", Icons.Outlined.PointOfSale, p.onLeaf, p.tomato,
                Modifier.weight(1.3f),
            ) { vm.tab(Page.Kasir) }
            QuickCard("Produk", Icons.Outlined.Inventory2, p.ink, p.surface, Modifier.weight(1f)) {
                vm.tab(Page.Products)
            }
            QuickCard(
                if (vm.activeShift == null) "Buka shift" else "Shift",
                Icons.Outlined.Schedule, p.ink, p.surface, Modifier.weight(1f),
            ) { vm.navigate(Page.Shift) }
        }

        if (vm.settings.requireShift && vm.activeShift == null) {
            Spacer(Modifier.height(12.dp))
            ShiftBanner { vm.navigate(Page.Shift) }
        }

        Spacer(Modifier.height(26.dp))
        SectionTitle(
            number = "01", title = "Stok menipis",
            subtitle = if (d?.lowStock?.isEmpty() == true) "Semua stok aman." else "Segera isi ulang sebelum habis.",
        ) {
            Text(
                "Lihat stok", style = MaterialTheme.typography.labelLarge, color = p.leaf,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null
                ) { vm.navigate(Page.Stock) },
            )
        }
        if (d == null || d.lowStock.isEmpty()) {
            PaperCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(34.dp).clip(CircleShape).background(p.leaf.copy(alpha = .1f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Inventory2, null, Modifier.size(17.dp), tint = p.leaf)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Belum ada produk yang menyentuh batas minimum.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
            }
        } else {
            PaperCard(Modifier.fillMaxWidth()) {
                d.lowStock.take(4).forEachIndexed { i, product ->
                    if (i > 0) DottedRule(Modifier.padding(horizontal = 16.dp))
                    Row(
                        Modifier.fillMaxWidth().clickable(
                            interactionSource = remember { MutableInteractionSource() }, indication = null
                        ) { vm.navigate(Page.ProductEditor(product.id)) }.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(product.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                            Text(
                                "Sisa ${product.stock.asQty()} ${product.unit} · minimum ${product.minStock.asQty()}",
                                style = MaterialTheme.typography.bodySmall, color = p.danger,
                            )
                        }
                        Icon(Icons.Outlined.WarningAmber, null, Modifier.size(17.dp), tint = p.marigold)
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        SectionTitle(
            number = "02", title = "Transaksi terakhir",
            subtitle = "Yang baru saja lewat di kasir.",
        ) {
            Text(
                "Semua", style = MaterialTheme.typography.labelLarge, color = p.leaf,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null
                ) { vm.tab(Page.Transactions) },
            )
        }
        PaperCard(Modifier.fillMaxWidth()) {
            val list = d?.recent.orEmpty()
            if (list.isEmpty()) {
                EmptyState(
                    "Belum ada transaksi.", "Tekan Kasir untuk mulai jualan pertama hari ini.",
                    icon = Icons.Outlined.ReceiptLong,
                )
            } else {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    list.forEachIndexed { i, txn ->
                        if (i > 0) DottedRule()
                        TxnRow(txn) { vm.navigate(Page.TxnDetail(txn.id)) }
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Bulan ini", d?.monthTotal?.asRupiah() ?: "Rp0", Modifier.weight(1f))
            MetricTile("Rata-rata", ((d?.todayTotal ?: 0L) / (d?.todayCount?.coerceAtLeast(1) ?: 1)).asRupiah(), Modifier.weight(1f))
            MetricTile("Produk aktif", "${vm.products.size}", Modifier.weight(1f))
        }
    }
}

@Composable
private fun RevenueCard(d: DashboardData?, onReport: () -> Unit) {
    val p = Kasku.palette
    Surface(shape = RoundedCornerShape(24.dp), color = p.leaf, modifier = Modifier.fillMaxWidth()) {
        Box {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(Color.White.copy(alpha = .06f), radius = size.minDimension * .7f, center = Offset(size.width * .92f, size.height * .05f))
                drawCircle(Color.White.copy(alpha = .04f), radius = size.minDimension * .4f, center = Offset(size.width * .05f, size.height * 1.1f))
            }
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "PENDAPATAN HARI INI", style = MaterialTheme.typography.labelSmall,
                        color = p.onLeaf.copy(alpha = .62f),
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(shape = RoundedCornerShape(6.dp), color = p.onLeaf.copy(alpha = .13f)) {
                        Text(
                            if (p.isDark) "LIVE" else "HARI INI",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.onLeaf.copy(alpha = .85f),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    (d?.todayTotal ?: 0L).asRupiah(),
                    fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    fontSize = 38.sp, lineHeight = 42.sp, letterSpacing = (-1).sp,
                    color = p.onLeaf, maxLines = 1,
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MiniStat("${d?.todayCount ?: 0}", "transaksi")
                    Box(Modifier.padding(horizontal = 14.dp).width(1.dp).height(24.dp).background(p.onLeaf.copy(alpha = .18f)))
                    MiniStat(d?.todayItems?.asQty() ?: "0", "item terjual")
                    Spacer(Modifier.weight(1f))
                    Surface(
                        onClick = onReport, shape = RoundedCornerShape(10.dp), color = p.onLeaf.copy(alpha = .13f),
                    ) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Laporan", style = MaterialTheme.typography.labelMedium, color = p.onLeaf)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Outlined.BarChart, null, Modifier.size(14.dp), tint = p.onLeaf)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String) {
    val p = Kasku.palette
    Column {
        Text(value, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = p.onLeaf)
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = p.onLeaf.copy(alpha = .55f))
    }
}

@Composable
private fun QuickCard(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, fg: Color, bg: Color, modifier: Modifier, onClick: () -> Unit) {
    val p = Kasku.palette
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(16.dp), color = bg, border = if (bg == p.surface) androidx.compose.foundation.BorderStroke(1.dp, p.line) else null) {
        Column(Modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, Modifier.size(20.dp), tint = fg)
            Spacer(Modifier.height(7.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun ShiftBanner(onOpen: () -> Unit) {
    val p = Kasku.palette
    Surface(
        shape = RoundedCornerShape(14.dp), color = p.marigold.copy(alpha = .14f),
        modifier = Modifier.fillMaxWidth().clickable(
            interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onOpen
        ),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.WarningAmber, null, Modifier.size(18.dp), tint = if (p.isDark) p.marigold else Color(0xFF7A5200))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Shift belum dibuka.", style = MaterialTheme.typography.titleSmall, color = p.ink)
                Text("Buka shift dulu supaya kas laci tetap ketahuan.", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            Icon(Icons.Outlined.Add, null, Modifier.size(18.dp), tint = p.ink)
        }
    }
}
