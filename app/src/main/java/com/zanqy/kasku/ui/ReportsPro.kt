package com.zanqy.kasku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.data.BestWorstReport
import com.zanqy.kasku.util.asDate
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah
import java.util.Calendar

@Composable
fun ReportsProScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var days by remember { mutableStateOf(30) }
    var mode by remember { mutableStateOf("pl") }
    val now = System.currentTimeMillis()
    val from = remember(days, now / 60000) {
        Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -days + 1)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val stamp = vm.txns.size * 1000L + vm.expenses.size
    val pl = remember(days, stamp, mode) { vm.repo.profitLoss(from, now) }
    val cf = remember(days, stamp, mode) { vm.repo.cashFlow(from, now) }
    val tax = remember(days, stamp, mode) { vm.repo.taxSummary(from, now) }
    val orderTypes = remember(days, stamp, mode) { vm.repo.orderTypeRows(from, now) }
    val mods = remember(days, stamp, mode) { vm.repo.modifierRows(from, now) }
    val bw = remember(days, stamp, mode) { vm.repo.bestWorst(from, now) }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar("Laporan Pro", subtitle = "Laba rugi, kas, pajak, add-on", onBack = { vm.back() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                listOf(7 to "7 hari", 30 to "30 hari", 90 to "90 hari", 365 to "1 tahun").forEach { (d, label) ->
                    KaskuChip(label, days == d) { days = d }
                }
            }
            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("pl" to "Laba Rugi", "cf" to "Arus Kas", "tax" to "Pajak").forEach { (m, label) ->
                        KaskuChip(label, mode == m, Modifier.weight(1f)) { mode = m }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("type" to "Tipe Pesanan", "mod" to "Add-on", "bw" to "Best & Worst").forEach { (m, label) ->
                        KaskuChip(label, mode == m, Modifier.weight(1f)) { mode = m }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            when (mode) {
                "pl" -> {
                    PaperCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            SectionLabel("LABA RUGI · ${days} HARI")
                            ReportRow("Penjualan kotor", pl.grossSales.asRupiah())
                            ReportRow("Diskon", "-${pl.discount.asRupiah()}", color = p.tomato)
                            ReportRow("Penjualan bersih", pl.netSales.asRupiah(), bold = true)
                            DottedRule(Modifier.padding(vertical = 6.dp))
                            ReportRow("Harga pokok penjualan", "-${pl.cogs.asRupiah()}", color = p.tomato)
                            ReportRow("Laba kotor", pl.grossProfit.asRupiah(), bold = true, color = p.leaf)
                            DottedRule(Modifier.padding(vertical = 6.dp))
                            ReportRow("Pengeluaran", "-${pl.expenses.asRupiah()}", color = p.tomato)
                            ReportRow("Laba bersih", pl.netProfit.asRupiah(), bold = true, color = if (pl.netProfit >= 0) p.leaf else p.tomato)
                            Spacer(Modifier.height(6.dp))
                            Text("${pl.txCount} transaksi lunas · pajak terkumpul ${pl.tax.asRupiah()}", style = MaterialTheme.typography.labelSmall, color = p.muted)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    PaperCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            SectionLabel("CATATAN")
                            Text("Laba rugi memakai HPP dari modal produk saat transaksi dan seluruh pengeluaran pada periode ini. Refund mengurangi penjualan dan HPP.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                        }
                    }
                }
                "cf" -> {
                    PaperCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            SectionLabel("ARUS KAS · ${days} HARI")
                            ReportRow("Penjualan tunai", cf.cashSales.asRupiah())
                            ReportRow("Pembayaran piutang", cf.debtPayments.asRupiah())
                            ReportRow("Total kas masuk", cf.totalIn.asRupiah(), bold = true, color = p.leaf)
                            DottedRule(Modifier.padding(vertical = 6.dp))
                            ReportRow("Pengeluaran tunai", "-${cf.expensesCash.asRupiah()}", color = p.tomato)
                            ReportRow("Total kas keluar", "-${cf.totalOut.asRupiah()}", color = p.tomato)
                            DottedRule(Modifier.padding(vertical = 6.dp))
                            ReportRow("Arus kas bersih", cf.net.asRupiah(), bold = true, color = if (cf.net >= 0) p.leaf else p.tomato)
                        }
                    }
                }
                "tax" -> {
                    PaperCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            SectionLabel("PAJAK · ${days} HARI")
                            ReportRow("Dasar pengenaan", tax.taxable.asRupiah())
                            ReportRow("Pajak terkumpul", tax.tax.asRupiah(), bold = true, color = p.leaf)
                            ReportRow("Transaksi kena pajak", tax.txCount.toString())
                            Spacer(Modifier.height(8.dp))
                            Text("Angka pajak diambil dari transaksi berstatus lunas dan refund pada periode ini.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                        }
                    }
                }
                "type" -> {
                    PaperCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            SectionLabel("TIPE PESANAN · ${days} HARI")
                            if (orderTypes.isEmpty()) Text("Belum ada transaksi.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                            orderTypes.forEach { row ->
                                val label = when (row.code) { "DINE_IN" -> "Makan di tempat"; "TAKEAWAY" -> "Dibungkus"; "DELIVERY" -> "Diantar"; else -> row.code }
                                ReportRow("$label · ${row.count}x", row.total.asRupiah())
                            }
                        }
                    }
                }
                "mod" -> {
                    PaperCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            SectionLabel("ADD-ON / MODIFIER · ${days} HARI")
                            if (mods.isEmpty()) Text("Belum ada penjualan dengan add-on.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                            mods.forEach { m ->
                                Column(Modifier.padding(vertical = 6.dp)) {
                                    Row(Modifier.fillMaxWidth()) {
                                        Text("${m.group} · ${m.option}", style = MaterialTheme.typography.titleSmall, color = p.ink, modifier = Modifier.weight(1f))
                                        Text(m.revenue.asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    }
                                    Text("${m.qty.asQty()} terjual · ${m.txCount} transaksi", style = MaterialTheme.typography.labelSmall, color = p.muted)
                                }
                            }
                        }
                    }
                }
                else -> {
                    BestWorstCard(bw, days)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelSmall, color = Kasku.palette.muted, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun ReportRow(label: String, value: String, bold: Boolean = false, color: Color = Kasku.palette.ink) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Kasku.palette.muted, modifier = Modifier.weight(1f))
        Text(
            value,
            fontFamily = FontFamily.Serif,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium,
            color = color,
        )
    }
}

@Composable
private fun BestWorstCard(bw: BestWorstReport, days: Int) {
    val p = Kasku.palette
    PaperCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            SectionLabel("BEST & WORST · $days HARI")
            ReportRow("Hari terbaik", bw.bestDay?.let { "${it.day} · ${it.total.asRupiah()}" } ?: "-", color = p.leaf)
            ReportRow("Hari terlemah", bw.worstDay?.let { "${it.day} · ${it.total.asRupiah()}" } ?: "-", color = p.tomato)
            DottedRule(Modifier.padding(vertical = 6.dp))
            Text("PRODUK TERLARIS", style = MaterialTheme.typography.labelSmall, color = p.muted)
            if (bw.topProducts.isEmpty()) Text("Belum ada data.", style = MaterialTheme.typography.bodySmall, color = p.muted)
            bw.topProducts.forEach { ReportRow(it.name, "${it.qty.asQty()} · ${it.amount.asRupiah()}") }
            DottedRule(Modifier.padding(vertical = 6.dp))
            Text("PRODUK PALING LAMBAT", style = MaterialTheme.typography.labelSmall, color = p.muted)
            if (bw.worstProducts.isEmpty()) Text("Belum ada data.", style = MaterialTheme.typography.bodySmall, color = p.muted)
            bw.worstProducts.forEach { ReportRow(it.name, "${it.qty.asQty()} · ${it.amount.asRupiah()}") }
            Spacer(Modifier.height(8.dp))
            Text("${bw.unsoldCount} produk aktif belum terjual dalam periode ini.", style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
    }
}
