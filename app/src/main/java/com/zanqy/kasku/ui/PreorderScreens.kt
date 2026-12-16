package com.zanqy.kasku.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.data.Preorder
import com.zanqy.kasku.util.asDateTime
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun PreorderFormScreen(vm: AppViewModel) {
    val p = Kasku.palette
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.US) }
    val initial = remember {
        val cal = Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1) }
        dateFmt.format(Date(cal.timeInMillis)) to timeFmt.format(Date(cal.timeInMillis))
    }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(initial.first) }
    var timeText by remember { mutableStateOf(initial.second) }
    var note by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    val totals = vm.totals()
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        TopBar("Pre-order", subtitle = "Pesanan ambil untuk pelanggan", onBack = { vm.back() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("${vm.cart.size} jenis · ${totals.itemCount.asQty()} item", style = MaterialTheme.typography.labelSmall, color = p.muted)
                    Spacer(Modifier.height(4.dp))
                    Text(totals.total.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall, color = p.ink)
                    Spacer(Modifier.height(4.dp))
                    Text("Ambil ${dateText.ifBlank { "-" }} jam ${timeText.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
            }
            Spacer(Modifier.height(12.dp))
            KaskuField(name, { name = it.take(60) }, "Nama pelanggan", placeholder = "Contoh: Bu Sari")
            Spacer(Modifier.height(10.dp))
            KaskuField(phone, { phone = it.filter { c -> c.isDigit() || c == '+' || c == '-' }.take(18) }, "Nomor HP (opsional)", keyboardType = KeyboardType.Phone, placeholder = "08xxxxxxxxxx")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KaskuField(dateText, { dateText = it.take(10) }, "Tanggal ambil", Modifier.weight(1f), placeholder = "2026-12-31")
                KaskuField(timeText, { timeText = it.take(5) }, "Jam ambil", Modifier.weight(1f), placeholder = "16:00")
            }
            Spacer(Modifier.height(10.dp))
            KaskuField(note, { note = it.take(100) }, "Catatan (opsional)", placeholder = "Contoh: tanpa sambal")
            if (err != null) Text(err ?: "", style = MaterialTheme.typography.bodySmall, color = p.danger, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(14.dp))
            KaskuButton("Simpan Pre-order", {
                val d = runCatching { dateFmt.parse(dateText) }.getOrNull()
                val t = runCatching { timeFmt.parse(timeText) }.getOrNull()
                if (d == null || t == null) { err = "Format tanggal YYYY-MM-DD dan jam HH:MM."; return@KaskuButton }
                val dCal = Calendar.getInstance().apply { time = d!! }
                val tCal = Calendar.getInstance().apply { time = t!! }
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, dCal.get(Calendar.YEAR)); set(Calendar.MONTH, dCal.get(Calendar.MONTH)); set(Calendar.DAY_OF_MONTH, dCal.get(Calendar.DAY_OF_MONTH))
                    set(Calendar.HOUR_OF_DAY, tCal.get(Calendar.HOUR_OF_DAY)); set(Calendar.MINUTE, tCal.get(Calendar.MINUTE)); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                if (vm.submitPreorder(name, phone, cal.timeInMillis, note)) vm.back() else err = vm.message ?: "Gagal menyimpan pre-order."
            }, Modifier.fillMaxWidth(), enabled = vm.cart.isNotEmpty(), icon = Icons.Outlined.Schedule)
            Spacer(Modifier.height(26.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreordersScreen(vm: AppViewModel) {
    val p = Kasku.palette
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar("Pre-order", subtitle = "${vm.preorders.size} pesanan", onBack = { vm.back() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (vm.preorders.isEmpty()) {
                EmptyState("Belum ada pre-order.", "Simpan dari keranjang kasir untuk pesanan ambil.", icon = Icons.Outlined.Schedule)
            } else {
                vm.preorders.forEach { order ->
                    PreorderCard(vm, order)
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreorderCard(vm: AppViewModel, order: Preorder) {
    val p = Kasku.palette
    val (label, tone) = when (order.status) {
        "NEW" -> "BARU" to StatusTone.Neutral
        "READY" -> "SIAP" to StatusTone.Warn
        "DONE" -> "SELESAI" to StatusTone.Good
        "CANCELLED" -> "BATAL" to StatusTone.Bad
        else -> order.status to StatusTone.Neutral
    }
    PaperCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(order.code, style = MaterialTheme.typography.labelSmall, color = p.muted)
                    Text(order.customerName, style = MaterialTheme.typography.titleMedium, color = p.ink)
                    Text(
                        listOfNotNull(
                            order.pickupAt?.let { "Ambil ${it.asDateTime()}" },
                            order.phone,
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall, color = p.muted,
                    )
                }
                StatusPill(label, tone)
            }
            Spacer(Modifier.height(6.dp))
            Text(order.total.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = p.ink)
            if (!order.note.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(order.note ?: "", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            if (order.status == "NEW" || order.status == "READY") {
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    KaskuButton("Proses", { vm.loadPreorder(order.id) })
                    KaskuButton("Selesai", { vm.setPreorderStatus(order.id, "DONE") }, tone = ButtonTone.Ghost)
                    KaskuButton("Batal", { vm.setPreorderStatus(order.id, "CANCELLED") }, tone = ButtonTone.Ghost)
                }
            }
        }
    }
}
