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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.Page
import com.zanqy.kasku.data.Customer
import com.zanqy.kasku.util.asDate
import com.zanqy.kasku.util.asDateTime
import com.zanqy.kasku.util.asRupiah

@Composable
fun CustomersScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var tab by remember { mutableStateOf("customers") }
    var q by remember { mutableStateOf("") }
    var payDebt by remember { mutableStateOf<Long?>(null) }
    val list = remember(vm.customers, q) {
        vm.customers.filter { q.isBlank() || it.name.contains(q, true) || it.phone?.contains(q) == true }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar("Pelanggan", subtitle = "${vm.customers.size} pelanggan") {
            if (tab == "customers") KaskuButton("Baru", { vm.navigate(Page.CustomerEditor()) }, icon = Icons.Outlined.Add)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
            KaskuChip("Pelanggan", tab == "customers", count = vm.customers.size) { tab = "customers" }
            KaskuChip("Bon", tab == "debts", count = vm.debts.count { it.remaining > 0 }) { tab = "debts" }
        }
        if (tab == "customers") {
            KaskuSearch(q, { q = it }, "Cari nama atau nomor...")
            Spacer(Modifier.height(8.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                if (list.isEmpty()) {
                    EmptyState("Belum ada pelanggan.", "Tambahkan pelanggan supaya bon dan riwayatnya tercatat.", icon = Icons.Outlined.People)
                } else list.forEachIndexed { i, c ->
                    if (i > 0) DottedRule()
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.navigate(Page.CustomerEditor(c.id)) }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Avatar(c.name, 38.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                            Text(
                                c.phone ?: "Tanpa nomor",
                                style = MaterialTheme.typography.bodySmall, color = p.muted,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(c.totalSpend.asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.ink)
                            if (c.debt > 0) Text("bon " + c.debt.asRupiah(), style = MaterialTheme.typography.labelSmall, color = p.tomato)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                val open = vm.debts.filter { it.remaining > 0 }
                if (open.isEmpty()) {
                    EmptyState("Tidak ada bon.", "Semua piutang pelanggan sudah lunas.", icon = Icons.Outlined.People)
                } else {
                    val total = open.sumOf { it.remaining }
                    Surface(shape = RoundedCornerShape(14.dp), color = p.tomato.copy(alpha = .08f), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(14.dp)) {
                            Text("Total bon berjalan", style = MaterialTheme.typography.bodySmall, color = p.muted)
                            Spacer(Modifier.weight(1f))
                            Text(total.asRupiah(), style = MaterialTheme.typography.titleMedium, color = p.tomato)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    open.forEach { d ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(d.customerName, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                Text(
                                    "Sejak ${d.createdAt.asDate()}",
                                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(d.remaining.asRupiah(), style = MaterialTheme.typography.titleSmall, color = p.tomato)
                                Text("dari ${d.amount.asRupiah()}", style = MaterialTheme.typography.labelSmall, color = p.muted)
                            }
                            Spacer(Modifier.width(10.dp))
                            Surface(onClick = { payDebt = d.id }, shape = RoundedCornerShape(9.dp), color = p.leaf) {
                                Text(
                                    "Bayar", style = MaterialTheme.typography.labelMedium, color = p.onLeaf,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                )
                            }
                        }
                        DottedRule()
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
    payDebt?.let { id ->
        val debt = vm.debts.firstOrNull { it.id == id }
        if (debt != null) PayDebtDialog(
            vm = vm, remaining = debt.remaining,
            onPay = { amount -> vm.payDebt(id, amount); payDebt = null },
            onClose = { payDebt = null },
        )
    }
}

@Composable
private fun PayDebtDialog(vm: AppViewModel, remaining: Long, onPay: (Long) -> Unit, onClose: () -> Unit) {
    val p = Kasku.palette
    var text by remember { mutableStateOf(remaining.toString()) }
    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(20.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(330.dp)) {
                Text("Bayar bon", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Text("Sisa ${remaining.asRupiah()}", style = MaterialTheme.typography.bodySmall, color = p.tomato)
                Spacer(Modifier.height(12.dp))
                KaskuField(text, { v -> text = v.filter { it.isDigit() }.take(9) }, "Jumlah bayar", keyboardType = KeyboardType.Number)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Lunas", "Setengah").forEach { label ->
                        Surface(
                            onClick = { text = (if (label == "Lunas") remaining else remaining / 2).toString() },
                            shape = RoundedCornerShape(8.dp), color = p.surface,
                        ) { Text(label, style = MaterialTheme.typography.labelMedium, color = p.inkSoft, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onClose, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Catat", {
                        val amount = text.toLongOrNull() ?: 0L
                        if (amount > 0) onPay(amount.coerceAtMost(remaining))
                    }, Modifier.weight(1.2f))
                }
            }
        }
    }
}

@Composable
fun CustomerEditorScreen(vm: AppViewModel) {
    val p = Kasku.palette
    val page = vm.page as? Page.CustomerEditor
    val id = page?.id ?: 0L
    val existing = remember(id) { vm.customers.firstOrNull { it.id == id } }
    var name by remember(id) { mutableStateOf(existing?.name ?: "") }
    var phone by remember(id) { mutableStateOf(existing?.phone ?: "") }
    var note by remember(id) { mutableStateOf(existing?.note ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar(if (id == 0L) "Pelanggan baru" else "Ubah pelanggan", onBack = { vm.back() }) {
            KaskuButton("Simpan", {
                if (name.isBlank()) { error = "Nama wajib diisi."; return@KaskuButton }
                if (vm.saveCustomer(Customer(id, name, phone.ifBlank { null }, note.ifBlank { null }))) vm.back()
            })
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    KaskuField(name, { name = it }, "Nama", placeholder = "Nama pelanggan")
                    Spacer(Modifier.height(12.dp))
                    KaskuField(phone, { phone = it }, "Nomor HP", placeholder = "08xxxxxxxxxx", keyboardType = KeyboardType.Phone)
                    Spacer(Modifier.height(12.dp))
                    KaskuField(note, { note = it }, "Catatan", placeholder = "Contoh: langganan kopi susu")
                    if (error != null) Text(error!!, style = MaterialTheme.typography.bodySmall, color = p.danger, modifier = Modifier.padding(top = 8.dp))
                }
            }
            if (existing != null && existing.debt > 0) {
                Spacer(Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(14.dp), color = p.tomato.copy(alpha = .08f), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp)) {
                        Text("Bon berjalan", style = MaterialTheme.typography.bodySmall, color = p.muted)
                        Spacer(Modifier.weight(1f))
                        Text(existing.debt.asRupiah(), style = MaterialTheme.typography.titleMedium, color = p.tomato)
                    }
                }
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
fun ShiftScreen(vm: AppViewModel) {
    val p = Kasku.palette
    val active = vm.activeShift
    var cashText by remember(active?.id) { mutableStateOf("") }
    var note by remember(active?.id) { mutableStateOf("") }
    val stats = remember(active?.id, vm.txns) { active?.let { vm.repo.shiftStats(it.id) } }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        TopBar("Shift", subtitle = if (active != null) "Sedang berjalan" else "Belum ada shift")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (active == null) {
                PaperCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(38.dp).clip(CircleShape).background(p.leaf.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Schedule, null, Modifier.size(18.dp), tint = p.leaf)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Buka shift", style = MaterialTheme.typography.titleLarge, color = p.ink)
                                Text("Catat modal awal di laci.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        KaskuField(cashText, { v -> cashText = v.filter { it.isDigit() }.take(9) }, "Uang awal di laci", keyboardType = KeyboardType.Number, placeholder = "0")
                        Spacer(Modifier.height(10.dp))
                        KaskuField(note, { note = it }, "Catatan (opsional)")
                        Spacer(Modifier.height(16.dp))
                        KaskuButton("Buka shift", {
                            vm.openShift(cashText.toLongOrNull() ?: 0L, note)
                            cashText = ""; note = ""
                        }, Modifier.fillMaxWidth())
                    }
                }
            } else {
                PaperCard(Modifier.fillMaxWidth(), color = p.ink) {
                    Column(Modifier.padding(18.dp)) {
                        val fg = if (p.isDark) p.bg else p.surface
                        Text("SHIFT BERJALAN", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = .55f))
                        Text(
                            active.openedAt.asDateTime(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                            fontSize = 22.sp, color = fg,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("Dibuka oleh ${active.openedBy}", style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = .7f))
                        Spacer(Modifier.height(14.dp))
                        Row {
                            ReportMini("${stats?.third ?: 0}", "transaksi", fg)
                            Spacer(Modifier.width(22.dp))
                            ReportMini((stats?.first ?: 0L).asRupiah(), "tunai", fg)
                            Spacer(Modifier.width(22.dp))
                            ReportMini((stats?.second ?: 0L).asRupiah(), "non-tunai", fg)
                        }
                        Spacer(Modifier.height(14.dp))
                        Row {
                            Text("Kas seharusnya", style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = .7f))
                            Spacer(Modifier.weight(1f))
                            Text(
                                vm.repo.cashExpected(active).asRupiah(),
                                fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = fg,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Modal awal ${active.openingCash.asRupiah()} + penjualan tunai - pengeluaran tunai",
                            style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = .5f),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                PaperCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Tutup shift", style = MaterialTheme.typography.titleLarge, color = p.ink)
                        Text("Hitung uang laci, lalu masukkan jumlahnya.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                        Spacer(Modifier.height(14.dp))
                        KaskuField(cashText, { v -> cashText = v.filter { it.isDigit() }.take(9) }, "Uang di laci sekarang", keyboardType = KeyboardType.Number, placeholder = "0")
                        Spacer(Modifier.height(10.dp))
                        KaskuField(note, { note = it }, "Catatan penutupan (opsional)")
                        Spacer(Modifier.height(14.dp))
                        val expected = vm.repo.cashExpected(active)
                        val counted = cashText.toLongOrNull()
                        if (counted != null) {
                            Row {
                                Text("Selisih", style = MaterialTheme.typography.bodySmall, color = p.muted)
                                Spacer(Modifier.weight(1f))
                                val diff = counted - expected
                                Text(
                                    (if (diff > 0) "+" else "") + diff.asRupiah(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (diff == 0L) p.leaf else p.tomato,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        KaskuButton("Tutup shift", {
                            val counted = cashText.toLongOrNull() ?: return@KaskuButton
                            vm.closeShift(counted, note); cashText = ""; note = ""
                        }, Modifier.fillMaxWidth(), tone = ButtonTone.Tomato, enabled = counted != null)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle(title = "Riwayat shift", subtitle = "30 shift terakhir")
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    if (vm.shifts.isEmpty()) Text("Belum ada shift.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                    else vm.shifts.take(12).forEachIndexed { i, s ->
                        if (i > 0) DottedRule(Modifier.padding(vertical = 6.dp))
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(s.openedAt.asDateTime(), style = MaterialTheme.typography.titleSmall, color = p.ink)
                                Text("oleh ${s.openedBy}", style = MaterialTheme.typography.labelSmall, color = p.muted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                StatusPill(if (s.status == "OPEN") "buka" else "tutup", if (s.status == "OPEN") StatusTone.Good else StatusTone.Neutral)
                                if (s.variance != null) Text(
                                    (if (s.variance!! > 0) "+" else "") + s.variance.asRupiah(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (s.variance == 0L) p.muted else p.tomato,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}
