package com.zanqy.kasku.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EventSeat
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.data.Expense
import com.zanqy.kasku.data.Product
import com.zanqy.kasku.data.Reservation
import com.zanqy.kasku.util.asDate
import com.zanqy.kasku.util.asDateTime
import com.zanqy.kasku.util.asQty
import com.zanqy.kasku.util.asRupiah
import com.zanqy.kasku.util.asTime
import com.zanqy.kasku.util.methodLabel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
private fun SwitchRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = Kasku.palette
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = p.ink)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
        Spacer(Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun ReceiptSettingsScreen(vm: AppViewModel) {
    val p = Kasku.palette
    val s = vm.settings
    var showLogo by remember(s) { mutableStateOf(s.showLogo) }
    var showAddress by remember(s) { mutableStateOf(s.showAddress) }
    var showCashier by remember(s) { mutableStateOf(s.showCashier) }
    var showDiscount by remember(s) { mutableStateOf(s.showDiscount) }
    var showPayment by remember(s) { mutableStateOf(s.showPayment) }
    var showFooter by remember(s) { mutableStateOf(s.showFooter) }
    var paper80 by remember(s) { mutableStateOf(s.paper80) }
    var autoCut by remember(s) { mutableStateOf(s.autoCut) }
    var footer by remember(s) { mutableStateOf(s.receiptFooter) }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        TopBar("Pengaturan Struk", subtitle = if (paper80) "Kertas 80mm" else "Kertas 58mm", onBack = { vm.back() }) {
            KaskuButton("Simpan", {
                vm.updateSettings(vm.settings.copy(
                    showLogo = showLogo, showAddress = showAddress, showCashier = showCashier,
                    showDiscount = showDiscount, showPayment = showPayment, showFooter = showFooter,
                    paper80 = paper80, autoCut = autoCut, receiptFooter = footer,
                ))
                vm.back()
            })
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text("PREVIEW STRUK", style = MaterialTheme.typography.labelSmall, color = p.muted)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(4.dp), color = Color(0xFFFDFBF2),
                    modifier = Modifier.width(if (paper80) 300.dp else 220.dp),
                    border = BorderStroke(1.dp, Color(0xFFE7E0CE)),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        if (showLogo) {
                            Text("K A S K U", fontFamily = FontFamily.Monospace, fontSize = 9.sp, letterSpacing = 2.sp, color = Color(0xFF6E6A5E))
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(
                            vm.settings.storeName.uppercase(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                            fontSize = 15.sp, color = Color(0xFF1C1B17),
                        )
                        if (showAddress && vm.settings.address.isNotBlank()) {
                            Text(vm.settings.address, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFF6E6A5E))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("--------------------------------", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFFD9D3C2))
                        Spacer(Modifier.height(6.dp))
                        Row {
                            Text("Nasi Goreng", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = Color(0xFF1C1B17), modifier = Modifier.weight(1f))
                            Text("18.000", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = Color(0xFF1C1B17))
                        }
                        Text("1 x 18.000", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF6E6A5E))
                        Spacer(Modifier.height(4.dp))
                        Row {
                            Text("Subtotal", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFF6E6A5E), modifier = Modifier.weight(1f))
                            Text("Rp20.000", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFF6E6A5E))
                        }
                        if (showDiscount) {
                            Row {
                                Text("Diskon", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFF6E6A5E), modifier = Modifier.weight(1f))
                                Text("-Rp2.000", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFF6E6A5E))
                            }
                        }
                        Row {
                            Text("TOTAL", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1B17), modifier = Modifier.weight(1f))
                            Text("Rp18.000", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1B17))
                        }
                        if (showCashier) Text("Kasir: ${vm.user?.name ?: "Kasir"}", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF6E6A5E))
                        if (showPayment) Text("Tunai Rp20.000", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF6E6A5E))
                        if (showFooter) {
                            Spacer(Modifier.height(8.dp))
                            Text(footer, fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = Color(0xFF6E6A5E))
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    SwitchRow("Logo Kasku", "Tampilkan wordmark di atas struk", showLogo) { showLogo = it }
                    DottedRule()
                    SwitchRow("Alamat toko", "Tampilkan alamat di bawah nama toko", showAddress) { showAddress = it }
                    DottedRule()
                    SwitchRow("Nama kasir", "Tampilkan siapa yang melayani", showCashier) { showCashier = it }
                    DottedRule()
                    SwitchRow("Diskon", "Tampilkan baris diskon", showDiscount) { showDiscount = it }
                    DottedRule()
                    SwitchRow("Pembayaran", "Tampilkan metode dan jumlah bayar", showPayment) { showPayment = it }
                    DottedRule()
                    SwitchRow("Footer", "Tampilkan teks penutup", showFooter) { showFooter = it }
                    DottedRule()
                    SwitchRow("Kertas 80mm", "Matikan untuk struk 58mm", paper80) { paper80 = it }
                    DottedRule()
                    SwitchRow("Auto cut", "Potong kertas otomatis bila printer mendukung", autoCut) { autoCut = it }
                }
            }
            Spacer(Modifier.height(12.dp))
            KaskuField(footer, { footer = it.take(120) }, "Teks footer", placeholder = "Terima kasih sudah mampir.")
            Spacer(Modifier.height(10.dp))
            Text(
                "Toggle di atas mengubah tampilan struk di aplikasi dan data yang dikirim ke printer. Cetak fisik butuh printer Bluetooth, belum aktif di versi ini.",
                style = MaterialTheme.typography.labelSmall, color = p.muted,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun PaymentsScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var all by remember { mutableStateOf(vm.repo.paymentMethods(true)) }
    var name by remember { mutableStateOf("") }
    fun reload() { all = vm.repo.paymentMethods(true) }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        TopBar("Metode Pembayaran", subtitle = "Aktif / nonaktif, tambah metode", onBack = { vm.back() })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                KaskuField(name, { name = it }, "Metode baru", placeholder = "Contoh: DANA / GoPay")
            }
            Spacer(Modifier.width(8.dp))
            KaskuButton("Tambah", {
                if (name.isNotBlank()) { vm.addPaymentMethod(name); name = ""; reload() }
            }, icon = Icons.Outlined.Add)
        }
        Spacer(Modifier.height(10.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            all.forEach { pm ->
                val isDefault = pm.isDefault
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(pm.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                            if (isDefault) {
                                Spacer(Modifier.width(6.dp))
                                StatusPill("default", StatusTone.Neutral)
                            }
                        }
                        Text(
                            "kode ${pm.code} · ${pm.kind.lowercase()}",
                            style = MaterialTheme.typography.labelSmall, color = p.muted,
                        )
                    }
                    Switch(checked = pm.active, onCheckedChange = {
                        vm.togglePaymentMethod(pm.id, it); reload()
                    })
                }
                DottedRule()
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Metode nonaktif tidak muncul di Checkout. Minimal satu metode harus tetap aktif.",
                style = MaterialTheme.typography.labelSmall, color = p.muted,
            )
        }
    }
}

@Composable
fun ExpensesScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var showForm by remember { mutableStateOf(false) }
    val total = vm.expenses.sumOf { it.amount }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        TopBar("Pengeluaran", subtitle = "${vm.expenses.size} catatan · ${total.asRupiah()}") {
            KaskuButton("Baru", { showForm = true }, icon = Icons.Outlined.Add)
        }
        if (vm.expenses.isEmpty()) {
            EmptyState("Belum ada pengeluaran.", "Catat belanja bahan, listrik, atau biaya lain di sini.", icon = Icons.Outlined.ReceiptLong)
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                vm.expenses.forEachIndexed { i, e ->
                    if (i > 0) DottedRule()
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(e.description, style = MaterialTheme.typography.titleSmall, color = p.ink)
                            Text(
                                listOf(e.code, e.category, e.createdAt.asDateTime(), methodLabel(e.method)).joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall, color = p.muted,
                            )
                            if (e.deductShift) Text(
                                "Potong kas shift", style = MaterialTheme.typography.labelSmall, color = p.tomato,
                            )
                        }
                        Text(
                            "-" + e.amount.asRupiah(), fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.tomato,
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
    if (showForm) ExpenseForm(vm) { showForm = false }
}

@Composable
private fun ExpenseForm(vm: AppViewModel, onClose: () -> Unit) {
    val p = Kasku.palette
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Belanja") }
    var desc by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(vm.paymentMethods.firstOrNull { it.kind == "CASH" }?.code ?: "CASH") }
    var note by remember { mutableStateOf("") }
    var deduct by remember { mutableStateOf(true) }
    var err by remember { mutableStateOf<String?>(null) }
    val amountValue = amount.toLongOrNull() ?: 0L

    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(22.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(360.dp).imePadding().verticalScroll(rememberScrollState())) {
                Text("Tambah pengeluaran", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(10.dp))
                Text(
                    amountValue.asRupiah(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    fontSize = 32.sp, color = p.ink,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10_000L, 50_000L, 100_000L).forEach { add ->
                        Surface(
                            onClick = { amount = ((amountValue + add)).toString() },
                            shape = RoundedCornerShape(8.dp), color = p.surfaceAlt,
                        ) {
                            Text("+${add / 1000}rb", style = MaterialTheme.typography.labelMedium, color = p.inkSoft, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                KaskuField(amount, { v -> amount = v.filter { it.isDigit() }.take(9) }, "Nominal (Rp)", keyboardType = KeyboardType.Number, placeholder = "0")
                Spacer(Modifier.height(10.dp))
                KaskuField(category, { category = it }, "Kategori", placeholder = "Belanja / Listrik / Lainnya")
                Spacer(Modifier.height(10.dp))
                KaskuField(desc, { desc = it }, "Keterangan", placeholder = "Contoh: Beli telur 1 kg")
                Spacer(Modifier.height(10.dp))
                Text("METODE BAYAR", style = MaterialTheme.typography.labelSmall, color = p.muted)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    vm.paymentMethods.filter { it.kind != "BON" }.forEach { pm ->
                        KaskuChip(pm.name, method == pm.code) { method = pm.code }
                    }
                }
                Spacer(Modifier.height(10.dp))
                KaskuField(note, { note = it }, "Catatan (opsional)")
                Spacer(Modifier.height(10.dp))
                if (vm.activeShift != null) {
                    SwitchRow(
                        "Potong dari kas shift",
                        "Uang keluar dari laci shift ${vm.activeShift?.openedBy ?: ""} (buka ${vm.activeShift?.openedAt?.asTime() ?: ""})",
                        deduct && method == "CASH",
                    ) { deduct = it }
                } else {
                    Text("Shift belum dibuka. Pengeluaran tetap tercatat tapi tidak memotong laci.", style = MaterialTheme.typography.labelSmall, color = p.tomato)
                }
                if (err != null) Text(err ?: "", style = MaterialTheme.typography.bodySmall, color = p.danger)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onClose, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Simpan", {
                        if (vm.addExpense(category, desc, amountValue, method, note, deduct && method == "CASH")) onClose()
                        else err = vm.message ?: "Gagal menyimpan."
                    }, Modifier.weight(1.2f))
                }
            }
        }
    }
}

@Composable
fun ReservationsScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var showForm by remember { mutableStateOf(false) }
    var edit by remember { mutableStateOf<Reservation?>(null) }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        TopBar("Reservasi", subtitle = "${vm.reservations.size} reservasi") {
            KaskuButton("Baru", { edit = null; showForm = true }, icon = Icons.Outlined.Add)
        }
        if (vm.reservations.isEmpty()) {
            EmptyState("Belum ada reservasi.", "Catat tamu yang akan datang supaya meja siap.", icon = Icons.Outlined.EventSeat)
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                vm.reservations.forEach { r ->
                    Surface(
                        shape = RoundedCornerShape(14.dp), color = p.surface, border = BorderStroke(1.dp, p.line),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { edit = r; showForm = true },
                    ) {
                        Column(Modifier.padding(13.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(r.name, style = MaterialTheme.typography.titleMedium, color = p.ink, modifier = Modifier.weight(1f))
                                StatusPill(reservationStatusLabel(r.status), reservationTone(r.status))
                            }
                            Text(
                                "${r.atTime.asDateTime()} · ${r.guests} tamu" + if (r.tableNo != null) " · Meja ${r.tableNo}" else "",
                                style = MaterialTheme.typography.bodySmall, color = p.muted,
                            )
                            if (!r.phone.isNullOrBlank()) Text(r.phone ?: "", style = MaterialTheme.typography.labelSmall, color = p.muted)
                            if (!r.note.isNullOrBlank()) Text(r.note ?: "", style = MaterialTheme.typography.labelSmall, color = p.inkSoft)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                when (r.status) {
                                    "PENDING" -> {
                                        ReservationAction("Konfirmasi", p.leaf, p.onLeaf) { vm.setReservationStatus(r.id, "CONFIRMED") }
                                        ReservationAction("Batalkan", p.tomato, p.onLeaf) { vm.setReservationStatus(r.id, "CANCELLED") }
                                    }
                                    "CONFIRMED" -> {
                                        ReservationAction("Tamu Datang", p.leaf, p.onLeaf) { vm.setReservationStatus(r.id, "SEATED") }
                                        ReservationAction("Batalkan", p.tomato, p.onLeaf) { vm.setReservationStatus(r.id, "CANCELLED") }
                                    }
                                    "SEATED" -> {
                                        ReservationAction("Selesai", p.leaf, p.onLeaf) { vm.setReservationStatus(r.id, "DONE") }
                                        ReservationAction("Batalkan", p.tomato, p.onLeaf) { vm.setReservationStatus(r.id, "CANCELLED") }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
    if (showForm) ReservationForm(vm, edit) { showForm = false; edit = null }
}

@Composable
private fun ReservationAction(label: String, bg: Color, fg: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(9.dp), color = bg) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
    }
}

fun reservationStatusLabel(status: String): String = when (status) {
    "PENDING" -> "Menunggu"
    "CONFIRMED" -> "Dikonfirmasi"
    "SEATED" -> "Duduk"
    "DONE" -> "Selesai"
    "CANCELLED" -> "Batal"
    else -> status
}

fun reservationTone(status: String): StatusTone = when (status) {
    "PENDING" -> StatusTone.Warn
    "CONFIRMED" -> StatusTone.Good
    "SEATED" -> StatusTone.Good
    "CANCELLED" -> StatusTone.Bad
    else -> StatusTone.Neutral
}

@Composable
private fun ReservationForm(vm: AppViewModel, existing: Reservation?, onClose: () -> Unit) {
    val p = Kasku.palette
    val fmtDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val fmtTime = remember { SimpleDateFormat("HH:mm", Locale.US) }
    val def = existing?.atTime ?: (System.currentTimeMillis() + 60 * 60 * 1000)
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var date by remember { mutableStateOf(fmtDate.format(def)) }
    var time by remember { mutableStateOf(fmtTime.format(def)) }
    var guests by remember { mutableStateOf((existing?.guests ?: 2).toString()) }
    var table by remember { mutableStateOf(existing?.tableNo ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(22.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(360.dp).imePadding().verticalScroll(rememberScrollState())) {
                Text(if (existing == null) "Buat reservasi" else "Ubah reservasi", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(12.dp))
                KaskuField(name, { name = it }, "Nama pelanggan", placeholder = "Contoh: Budi")
                Spacer(Modifier.height(8.dp))
                KaskuField(phone, { phone = it.filter { c -> c.isDigit() || c == '+' } }, "Nomor HP (opsional)", keyboardType = KeyboardType.Phone)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuField(date, { date = it.take(10) }, "Tanggal", Modifier.weight(1.2f), placeholder = "2026-12-16")
                    KaskuField(time, { time = it.take(5) }, "Jam", Modifier.weight(1f), placeholder = "18:30")
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuField(guests, { guests = it.filter { c -> c.isDigit() }.take(3) }, "Jumlah tamu", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    KaskuField(table, { table = it.take(12) }, "Meja (opsional)", Modifier.weight(1f), placeholder = "5 / VIP-A")
                }
                Spacer(Modifier.height(8.dp))
                KaskuField(note, { note = it }, "Catatan (opsional)")
                if (err != null) Text(err ?: "", style = MaterialTheme.typography.bodySmall, color = p.danger)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onClose, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Simpan", {
                        val d = runCatching { fmtDate.parse(date) }.getOrNull()
                        val t = runCatching { fmtTime.parse(time) }.getOrNull()
                        if (name.isBlank()) { err = "Nama pelanggan wajib diisi."; return@KaskuButton }
                        if (d == null || t == null) { err = "Format tanggal YYYY-MM-DD dan jam HH:mm."; return@KaskuButton }
                        val cal = Calendar.getInstance()
                        cal.timeInMillis = d.time
                        val tc = Calendar.getInstance().apply { timeInMillis = t.time }
                        cal.set(Calendar.HOUR_OF_DAY, tc.get(Calendar.HOUR_OF_DAY))
                        cal.set(Calendar.MINUTE, tc.get(Calendar.MINUTE))
                        cal.set(Calendar.SECOND, 0)
                        val ok = vm.saveReservation(existing?.id ?: 0L, name, phone, cal.timeInMillis, guests.toIntOrNull() ?: 2, table, note)
                        if (ok) onClose() else err = vm.message ?: "Gagal menyimpan."
                    }, Modifier.weight(1.2f))
                }
            }
        }
    }
}


@Composable
fun StockAddScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var selected by remember { mutableStateOf<Product?>(null) }
    var picker by remember { mutableStateOf(false) }
    var qty by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var batchNo by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    val fmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val prod = selected
    val batches = remember(prod?.id, vm.products) { if (prod == null) emptyList() else vm.repo.productBatches(prod.id) }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        TopBar("Tambah Stok", subtitle = "Batch, harga beli, dan kedaluwarsa", onBack = { vm.back() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (prod == null) {
                Text("Pilih produk yang mau ditambah stoknya.", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                Spacer(Modifier.height(10.dp))
                KaskuButton("Pilih produk", { picker = true }, Modifier.fillMaxWidth(), icon = Icons.Outlined.Add)
            } else {
                PaperCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(prod.name, style = MaterialTheme.typography.titleLarge, color = p.ink)
                                Text(
                                    "Stok sekarang ${prod.stock.asQty()} ${prod.unit} · harga beli terakhir ${prod.cost.asRupiah()}",
                                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                                )
                            }
                            KaskuButton("Ganti", { picker = true }, tone = ButtonTone.Ghost)
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KaskuField(qty, { v -> qty = v.filter { c -> c.isDigit() || c == '.' } }, "Jumlah (${prod.unit})", Modifier.weight(1f), keyboardType = KeyboardType.Decimal, placeholder = "0")
                            KaskuField(cost, { v -> cost = v.filter { it.isDigit() }.take(9) }, "Harga beli / ${prod.unit}", Modifier.weight(1f), keyboardType = KeyboardType.Number, placeholder = prod.cost.toString())
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KaskuField(batchNo, { batchNo = it.take(24) }, "Nomor batch (opsional)", Modifier.weight(1f), placeholder = "B-001")
                            KaskuField(expiry, { expiry = it.take(10) }, "Expired (opsional)", Modifier.weight(1f), placeholder = "2026-12-31")
                        }
                        Spacer(Modifier.height(10.dp))
                        KaskuField(supplier, { supplier = it.take(60) }, "Supplier (opsional)", placeholder = "Nama pemasok")
                        Spacer(Modifier.height(10.dp))
                        KaskuField(note, { note = it.take(80) }, "Catatan (opsional)")
                        if (err != null) Text(err ?: "", style = MaterialTheme.typography.bodySmall, color = p.danger, modifier = Modifier.padding(top = 6.dp))
                        Spacer(Modifier.height(14.dp))
                        KaskuButton("Simpan Stok", {
                            val q = qty.toDoubleOrNull() ?: 0.0
                            if (q <= 0) { err = "Jumlah stok harus lebih dari 0."; return@KaskuButton }
                            val exp = if (expiry.isBlank()) null else runCatching {
                                val d = fmt.parse(expiry) ?: return@runCatching null
                                val cal = Calendar.getInstance().apply { timeInMillis = d.time; set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59) }
                                cal.timeInMillis
                            }.getOrNull()
                            if (expiry.isNotBlank() && exp == null) { err = "Format expired YYYY-MM-DD."; return@KaskuButton }
                            if (vm.addStock(prod.id, q, cost.toLongOrNull() ?: prod.cost, batchNo, exp, supplier, note)) vm.back()
                            else err = vm.message ?: "Gagal menambah stok."
                        }, Modifier.fillMaxWidth(), icon = Icons.Outlined.Add)
                    }
                }
            }
            if (prod != null && batches.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Text("BATCH AKTIF", style = MaterialTheme.typography.labelSmall, color = p.muted)
                Spacer(Modifier.height(6.dp))
                PaperCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        batches.forEachIndexed { i, b ->
                            if (i > 0) DottedRule(Modifier.padding(vertical = 6.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(b.batchNo ?: "Tanpa batch", style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    Text(
                                        listOfNotNull(
                                            b.expiryAt?.let { "Exp ${it.asDate()}" },
                                            b.supplier,
                                            "HPP ${b.cost.asRupiah()}",
                                        ).joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall, color = p.muted,
                                    )
                                }
                                Text("${b.qty.asQty()} ${prod.unit}", style = MaterialTheme.typography.titleSmall, color = p.leaf)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (picker) {
        Dialog(onDismissRequest = { picker = false }) {
            Surface(shape = RoundedCornerShape(22.dp), color = p.bg) {
                Column(Modifier.padding(18.dp).width(380.dp).height(520.dp)) {
                    Text("Pilih produk", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                    Spacer(Modifier.height(10.dp))
                    var query by remember { mutableStateOf("") }
                    KaskuSearch(query, { query = it }, "Cari produk...")
                    Spacer(Modifier.height(8.dp))
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        vm.products.filter { query.isBlank() || it.name.contains(query, true) }.forEach { item ->
                            Row(
                                Modifier.fillMaxWidth().clickable { selected = item; picker = false }.padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    Text("${item.stock.asQty()} ${item.unit} · ${item.cost.asRupiah()}", style = MaterialTheme.typography.labelSmall, color = p.muted)
                                }
                            }
                            DottedRule()
                        }
                    }
                    KaskuButton("Tutup", { picker = false }, Modifier.fillMaxWidth(), tone = ButtonTone.Ghost)
                }
            }
        }
    }
}
