package com.zanqy.kasku.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.Page
import com.zanqy.kasku.data.DayPoint
import com.zanqy.kasku.data.NamedAmount
import com.zanqy.kasku.data.TxnWithLines
import com.zanqy.kasku.util.asDate
import com.zanqy.kasku.util.asDayLabel
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah
import com.zanqy.kasku.util.buildReceiptText
import com.zanqy.kasku.util.daysAgoStart
import com.zanqy.kasku.util.endOfDay
import com.zanqy.kasku.util.methodLabel
import com.zanqy.kasku.util.orderTypeLabel
import com.zanqy.kasku.util.shareText
import com.zanqy.kasku.util.startOfDay

@Composable
fun TransactionsScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var days by remember { mutableStateOf(1) }
    LaunchedEffect(days, vm.txns) { }
    val from = if (days <= 0) 0L else daysAgoStart(days - 1)
    val list = remember(days, vm.txns) { vm.repo.transactions(250, from, endOfDay()) }
    val sum = list.sumOf { it.total }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar("Riwayat", subtitle = "${list.size} transaksi")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
            listOf(1 to "Hari ini", 7 to "7 hari", 30 to "30 hari", 0 to "Semua").forEach { (d, label) ->
                KaskuChip(label, days == d) { days = d }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 6.dp)) {
            MetricTile("Total", sum.asRupiah(), Modifier.weight(1.4f))
            MetricTile("Transaksi", "${list.size}", Modifier.weight(1f))
            MetricTile("Rata-rata", (if (list.isEmpty()) 0 else sum / list.size).asRupiah(), Modifier.weight(1.2f))
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (list.isEmpty()) {
                EmptyState("Belum ada transaksi.", "Transaksi yang tersimpan akan muncul di sini.", icon = Icons.Outlined.ReceiptLong)
            } else {
                var lastDay = ""
                list.forEach { txn ->
                    val day = txn.createdAt.asDayLabel()
                    if (day != lastDay) {
                        lastDay = day
                        Spacer(Modifier.height(10.dp))
                        Text(
                            day.uppercase(), style = MaterialTheme.typography.labelSmall,
                            color = p.muted, modifier = Modifier.padding(vertical = 6.dp),
                        )
                    }
                    TxnRow(txn) { vm.navigate(Page.TxnDetail(txn.id)) }
                    DottedRule()
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun TxnDetailScreen(vm: AppViewModel) {
    val p = Kasku.palette
    val context = LocalContext.current
    val page = vm.page as? Page.TxnDetail
    val id = page?.id ?: 0L
    var refresh by remember { mutableStateOf(0) }
    val data: TxnWithLines? = remember(id, refresh) { vm.repo.txnDetail(id) }
    var showRefund by remember { mutableStateOf(false) }

    if (data == null) {
        EmptyState("Transaksi tidak ditemukan.", "Mungkin sudah dihapus.")
        return
    }
    val txn = data.txn
    val text = remember(data) { buildReceiptText(vm.settings, txn, data.lines) }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar("Detail transaksi", subtitle = txn.code, onBack = { vm.back() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(txn.code, style = MaterialTheme.typography.titleLarge, color = p.ink)
                            Text(
                                txn.createdAt.asDate("EEEE, d MMM yyyy · HH:mm"),
                                style = MaterialTheme.typography.bodySmall, color = p.muted,
                            )
                        }
                        StatusPill(
                            when (txn.status) {
                                "PAID" -> "lunas"
                                "REFUND" -> "refund"
                                "REFUNDED" -> "dibatalkan"
                                else -> txn.status.lowercase()
                            },
                            when (txn.status) {
                                "PAID" -> StatusTone.Good
                                else -> StatusTone.Bad
                            },
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    DottedRule()
                    Spacer(Modifier.height(10.dp))
                    InfoRow("Kasir", txn.cashier)
                    InfoRow("Tipe", orderTypeLabel(txn.orderType))
                    InfoRow("Metode", methodLabel(txn.method))
                    if (!txn.customerName.isNullOrBlank()) InfoRow("Pelanggan", txn.customerName)
                    if (!txn.note.isNullOrBlank()) InfoRow("Catatan", txn.note)
                }
            }
            Spacer(Modifier.height(12.dp))
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("ITEM", style = MaterialTheme.typography.labelSmall, color = p.muted)
                    Spacer(Modifier.height(8.dp))
                    data.lines.forEach { l ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text(l.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                Text(
                                    "${l.qty.asQty()} × ${l.price.asRupiah()}",
                                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                                )
                            }
                            Text(l.subtotal.asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.ink)
                        }
                    }
                    DottedRule(Modifier.padding(vertical = 8.dp))
                    InfoRow("Subtotal", txn.subtotal.asRupiah())
                    if (txn.discount > 0) InfoRow("Diskon", "-" + txn.discount.asRupiah())
                    if (txn.tax > 0) InfoRow("Pajak", txn.tax.asRupiah())
                    Spacer(Modifier.height(6.dp))
                    Row {
                        Text("TOTAL", style = MaterialTheme.typography.labelSmall, color = p.muted)
                        Spacer(Modifier.weight(1f))
                        Text(
                            txn.total.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                            fontSize = 24.sp, color = p.ink,
                        )
                    }
                    InfoRow(methodLabel(txn.method), txn.paid.asRupiah())
                    if (txn.change > 0) InfoRow("Kembalian", txn.change.asRupiah())
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KaskuButton("Bagikan", { context.shareText(text, "Struk ${txn.code}") }, Modifier.weight(1f), icon = Icons.Outlined.Share)
                if (txn.status == "PAID") {
                    KaskuButton("Refund", { showRefund = true }, Modifier.weight(1f), tone = ButtonTone.Ghost)
                }
            }
            if (txn.status == "REFUNDED") {
                Spacer(Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = p.danger.copy(alpha = .08f)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WarningAmber, null, Modifier.size(17.dp), tint = p.danger)
                        Spacer(Modifier.width(8.dp))
                        Text("Transaksi ini sudah direfund penuh.", style = MaterialTheme.typography.bodySmall, color = p.danger)
                    }
                }
            }
            Spacer(Modifier.height(30.dp))
        }
    }
    if (showRefund) {
        RefundDialog(vm, txn.id, txn.code) {
            showRefund = false
            refresh++
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val p = Kasku.palette
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.width(90.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = p.inkSoft, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RefundDialog(vm: AppViewModel, txnId: Long, code: String, onDone: () -> Unit) {
    val p = Kasku.palette
    var reason by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDone) {
        Surface(shape = RoundedCornerShape(20.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(340.dp)) {
                Text("Refund transaksi?", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Seluruh item $code akan dikembalikan ke stok dan transaksi ditandai batal. Tindakan ini tidak bisa diurungkan.",
                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                )
                Spacer(Modifier.height(14.dp))
                KaskuField(reason, { reason = it }, "Alasan (opsional)", placeholder = "Contoh: pesanan salah")
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onDone, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Ya, refund", {
                        vm.refund(txnId, reason.ifBlank { "Refund dari aplikasi" })
                        onDone()
                    }, Modifier.weight(1.2f), tone = ButtonTone.Tomato)
                }
            }
        }
    }
}

@Composable
fun ReportsScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var days by remember { mutableStateOf(7) }
    LaunchedEffect(days) { vm.loadReport(days) }
    val r = vm.report
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar("Laporan", subtitle = "Ringkasan performa tokomu")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
            listOf(1 to "Hari ini", 7 to "7 hari", 30 to "30 hari").forEach { (d, label) ->
                KaskuChip(label, days == d) { days = d }
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PaperCard(Modifier.fillMaxWidth(), color = p.ink) {
                Column(Modifier.padding(18.dp)) {
                    Text("PENDAPATAN", style = MaterialTheme.typography.labelSmall, color = (if (p.isDark) p.bg else p.surface).copy(alpha = .6f))
                    Text(
                        (r?.total ?: 0L).asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                        fontSize = 34.sp, color = if (p.isDark) p.bg else p.surface,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row {
                        ReportMini("${r?.count ?: 0}", "transaksi", if (p.isDark) p.bg else p.surface)
                        Spacer(Modifier.width(24.dp))
                        ReportMini((r?.items ?: 0.0).asQty(), "item", if (p.isDark) p.bg else p.surface)
                        Spacer(Modifier.width(24.dp))
                        ReportMini((r?.profit ?: 0L).asRupiah(), "laba kotor", if (p.isDark) p.bg else p.surface)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            SectionTitle(title = "Tren penjualan", subtitle = if (days == 1) "Per jam belum tersedia, lihat per hari." else "Total per hari")
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    BarChart(r?.byDay.orEmpty())
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Rata-rata ${(r?.average ?: 0L).asRupiah()} per transaksi",
                        style = MaterialTheme.typography.labelSmall, color = p.muted,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle(title = "Produk terlaris", subtitle = "Berdasarkan jumlah terjual")
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    val tops = r?.topProducts.orEmpty()
                    if (tops.isEmpty()) Text("Belum ada penjualan.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                    else tops.forEachIndexed { i, item ->
                        if (i > 0) DottedRule(Modifier.padding(vertical = 6.dp))
                        RankRow(index = i + 1, name = item.name, amount = item.amount, qty = item.qty, max = tops.first().amount)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle(title = "Kategori", subtitle = "Kontribusi penjualan")
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    val cats = r?.byCategory.orEmpty()
                    if (cats.isEmpty()) Text("Belum ada data.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                    else cats.forEachIndexed { i, c ->
                        if (i > 0) DottedRule(Modifier.padding(vertical = 6.dp))
                        RankRow(i + 1, c.name, c.amount, c.qty, cats.first().amount)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle(title = "Metode bayar", subtitle = "Total per metode")
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    val methods = r?.byMethod.orEmpty()
                    if (methods.isEmpty()) Text("Belum ada data.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                    else methods.forEachIndexed { i, m ->
                        if (i > 0) DottedRule(Modifier.padding(vertical = 6.dp))
                        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                            Text(methodLabel(m.name), style = MaterialTheme.typography.titleSmall, color = p.ink, modifier = Modifier.weight(1f))
                            Text(m.amount.asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.ink)
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            KaskuButton("Bagikan ringkasan", {
                val body = buildString {
                    appendLine("LAPORAN KASKU - ${days} HARI")
                    appendLine(vm.settings.storeName)
                    appendLine("Pendapatan: ${(r?.total ?: 0L).asRupiah()}")
                    appendLine("Transaksi: ${r?.count ?: 0}")
                    appendLine("Item: ${(r?.items ?: 0.0).asQty()}")
                    appendLine("Laba kotor: ${(r?.profit ?: 0L).asRupiah()}")
                    appendLine()
                    appendLine("Terlaris:")
                    r?.topProducts?.take(5)?.forEach { appendLine("- ${it.name}: ${it.qty.asQty()} (${it.amount.asRupiah()})") }
                }
                context.shareText(body, "Laporan Kasku")
            }, Modifier.fillMaxWidth(), tone = ButtonTone.Ghost)
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
fun ReportMini(value: String, label: String, color: Color) {
    Column {
        Text(value, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = color)
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = .55f))
    }
}

@Composable
private fun BarChart(points: List<DayPoint>) {
    val p = Kasku.palette
    if (points.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
            Text("Belum ada data.", style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
        return
    }
    val max = points.maxOf { it.total }.coerceAtLeast(1L)
    Column {
        Canvas(Modifier.fillMaxWidth().height(120.dp)) {
            val gap = 6.dp.toPx()
            val barW = ((size.width - gap * (points.size - 1).coerceAtLeast(0)) / points.size).coerceAtLeast(2f)
            points.forEachIndexed { i, pt ->
                val h = (pt.total.toFloat() / max.toFloat() * size.height).coerceAtLeast(if (pt.total > 0) 3f else 1f)
                val x = i * (barW + gap)
                drawRoundRect(
                    color = if (i == points.lastIndex) p.tomato else p.leaf.copy(alpha = .75f),
                    topLeft = Offset(x, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(points.first().day, style = MaterialTheme.typography.labelSmall, color = p.muted)
            if (points.size > 2) Text(points[points.size / 2].day, style = MaterialTheme.typography.labelSmall, color = p.muted)
            Text(points.last().day, style = MaterialTheme.typography.labelSmall, color = p.muted)
        }
    }
}

@Composable
private fun RankRow(index: Int, name: String, amount: Long, qty: Double, max: Long) {
    val p = Kasku.palette
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            index.toString().padStart(2, '0'), fontFamily = FontFamily.Monospace,
            fontSize = 10.sp, color = p.tomato, modifier = Modifier.width(24.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleSmall, color = p.ink, maxLines = 1)
            Spacer(Modifier.height(3.dp))
            Box(Modifier.fillMaxWidth(0.9f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(p.surfaceAlt)) {
                Box(
                    Modifier.fillMaxWidth((amount.toFloat() / max.coerceAtLeast(1L)).coerceIn(0f, 1f))
                        .height(4.dp).clip(RoundedCornerShape(2.dp)).background(p.leaf)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(amount.asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.ink)
            Text("${qty.asQty()} terjual", style = MaterialTheme.typography.labelSmall, color = p.muted)
        }
    }
}
