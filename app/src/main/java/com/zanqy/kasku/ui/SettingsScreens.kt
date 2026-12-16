package com.zanqy.kasku.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Upload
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.Page
import com.zanqy.kasku.data.StoreSettings
import com.zanqy.kasku.util.asRupiah
import com.zanqy.kasku.util.asDate
import com.zanqy.kasku.util.shareText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val p = Kasku.palette
    val context = LocalContext.current
    val s = vm.settings
    var storeName by remember(s) { mutableStateOf(s.storeName) }
    var address by remember(s) { mutableStateOf(s.address) }
    var phone by remember(s) { mutableStateOf(s.phone) }
    var footer by remember(s) { mutableStateOf(s.receiptFooter) }
    var taxEnabled by remember(s) { mutableStateOf(s.taxEnabled) }
    var taxPercent by remember(s) { mutableStateOf(s.taxPercent.toString()) }
    var requireShift by remember(s) { mutableStateOf(s.requireShift) }
    var round100 by remember(s) { mutableStateOf(s.roundTo100) }
    var showAddUser by remember { mutableStateOf(false) }
    var editUser by remember { mutableStateOf<com.zanqy.kasku.data.User?>(null) }
    var restoreText by remember { mutableStateOf<String?>(null) }
    var showReset by remember { mutableStateOf(false) }
    var showLogout by remember { mutableStateOf(false) }

    val exportBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(vm.repo.exportJson().toByteArray())
                }
                vm.repo.prefs.markBackup()
                vm.emit("Backup tersimpan.")
            }.onFailure { vm.emit("Backup gagal: ${it.message}") }
        }
    }
    val importBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                restoreText = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.onFailure { vm.emit("File tidak bisa dibaca.") }
        }
    }

    fun save() {
        vm.updateSettings(
            s.copy(
                storeName = storeName.ifBlank { "Kasku" },
                address = address,
                phone = phone,
                receiptFooter = footer,
                taxEnabled = taxEnabled,
                taxPercent = (taxPercent.toIntOrNull() ?: 0).coerceIn(0, 100),
                requireShift = requireShift,
                roundTo100 = round100,
            )
        )
    }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        TopBar("Pengaturan", subtitle = vm.settings.storeName)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            SectionTitle(title = "Profil toko", subtitle = "Muncul di struk dan aplikasi.")
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    KaskuField(storeName, { storeName = it }, "Nama toko", placeholder = "Contoh: Warung Bu Tini")
                    Spacer(Modifier.height(12.dp))
                    KaskuField(address, { address = it }, "Alamat", placeholder = "Alamat singkat")
                    Spacer(Modifier.height(12.dp))
                    KaskuField(phone, { phone = it }, "Telepon", placeholder = "08xxxxxxxxxx", keyboardType = KeyboardType.Phone)
                    Spacer(Modifier.height(12.dp))
                    KaskuField(footer, { footer = it }, "Tulisan di struk", placeholder = "Terima kasih sudah mampir")
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle(title = "Kasir", subtitle = "Aturan saat jualan.")
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    ToggleRow("Wajib buka shift", "Kasir harus buka shift sebelum transaksi", requireShift) {
                        requireShift = it
                    }
                    DottedRule(Modifier.padding(horizontal = 16.dp))
                    ToggleRow("Pajak", "Tambahkan pajak ke total", taxEnabled) { taxEnabled = it }
                    if (taxEnabled) {
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Persentase", style = MaterialTheme.typography.bodySmall, color = p.muted)
                            Spacer(Modifier.weight(1f))
                            Box(Modifier.width(90.dp)) {
                                KaskuField(taxPercent, { v -> taxPercent = v.filter { it.isDigit() }.take(3) }, "Pajak %", keyboardType = KeyboardType.Number)
                            }
                        }
                    }
                    DottedRule(Modifier.padding(horizontal = 16.dp))
                    ToggleRow("Bulatkan ke 100", "Total dibulatkan ke atas ke kelipatan 100", round100) { round100 = it }
                }
            }
            Spacer(Modifier.height(10.dp))
            KaskuButton("Simpan pengaturan", { save() }, Modifier.fillMaxWidth())

            Spacer(Modifier.height(22.dp))
            SectionTitle(title = "Pengguna", subtitle = "Owner dan kasir.")
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    vm.users.forEach { u ->
                        Row(
                            Modifier.fillMaxWidth().clickable { editUser = u }.padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Avatar(u.name, 34.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(u.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                Text(
                                    if (u.role == "OWNER") "Owner" else "Kasir",
                                    style = MaterialTheme.typography.labelSmall, color = p.muted,
                                )
                            }
                            if (u.id == vm.user?.id) StatusPill(" kamu", StatusTone.Good)
                        }
                        DottedRule(Modifier.padding(horizontal = 16.dp))
                    }
                    Row(
                        Modifier.fillMaxWidth().clickable { showAddUser = true }.padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Add, null, Modifier.size(17.dp), tint = p.leaf)
                        Spacer(Modifier.width(8.dp))
                        Text("Tambah pengguna", style = MaterialTheme.typography.titleSmall, color = p.leaf)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle(title = "Data", subtitle = "Semua tersimpan di perangkat ini.")
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    ActionRow(Icons.Outlined.Download, "Backup ke file", "Simpan semua data sebagai JSON") {
                        val name = "kasku-backup-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".json"
                        exportBackup.launch(name)
                    }
                    DottedRule(Modifier.padding(horizontal = 16.dp))
                    ActionRow(Icons.Outlined.Restore, "Pulihkan dari backup", "Ganti data dengan isi file backup") {
                        importBackup.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }
                    DottedRule(Modifier.padding(horizontal = 16.dp))
                    ActionRow(Icons.Outlined.Upload, "Impor produk / pelanggan", "Dari file CSV") {
                        vm.navigate(Page.ImportData)
                    }
                    DottedRule(Modifier.padding(horizontal = 16.dp))
                    ActionRow(Icons.Outlined.DeleteSweep, "Hapus semua data", "Kembali ke kondisi awal", danger = true) {
                        showReset = true
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle(title = "Tentang", subtitle = "Kasku 1.1.0")
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandMark(34.dp, onLeaf = false)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Wordmark(18)
                            Text("Kasir pribadi, offline.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                        }
                        Spacer(Modifier.weight(1f))
                        Text("v1.0", style = MaterialTheme.typography.labelSmall, color = p.muted)
                    }
                    Spacer(Modifier.height(12.dp))
                    DottedRule()
                    Spacer(Modifier.height(10.dp))
                    InfoLine("Penyimpanan", "SQLite lokal, tanpa server")
                    InfoLine("Backup terakhir", vm.repo.prefs.backedUpOn().ifBlank { "belum pernah" })
                    InfoLine("Jumlah produk", "${vm.products.size}")
                    InfoLine("Jumlah transaksi", "${vm.repo.transactions(10000).size}")
                }
            }
            Spacer(Modifier.height(12.dp))
            KaskuButton("Keluar akun", { showLogout = true }, Modifier.fillMaxWidth(), tone = ButtonTone.Ghost)
            Spacer(Modifier.height(30.dp))
        }
    }

    if (showAddUser) AddUserDialog(vm) { showAddUser = false }
    editUser?.let { u -> RenameUserDialog(vm, u) { editUser = null } }
    if (restoreText != null) {
        RestoreDialog(onCancel = { restoreText = null }) {
            val ok = vm.repo.importJson(restoreText!!)
            restoreText = null
            if (ok) {
                vm.logout()
                vm.emit("Backup dipulihkan. Silakan masuk lagi.")
            } else vm.emit("File backup tidak valid.")
        }
    }
    if (showReset) ResetDialog(onCancel = { showReset = false }) {
        vm.resetAllData()
        vm.emit("Semua data dihapus.")
        showReset = false
    }
    if (showLogout) {
        Dialog(onDismissRequest = { showLogout = false }) {
            Surface(shape = RoundedCornerShape(20.dp), color = p.bg) {
                Column(Modifier.padding(20.dp).width(320.dp)) {
                    Text("Keluar akun?", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                    Text("Data tetap tersimpan. Kamu perlu PIN untuk masuk lagi.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KaskuButton("Batal", { showLogout = false }, Modifier.weight(1f), tone = ButtonTone.Ghost)
                        KaskuButton("Keluar", { showLogout = false; vm.logout() }, Modifier.weight(1f), tone = ButtonTone.Tomato)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = Kasku.palette
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = p.ink)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
        Box(
            Modifier.width(44.dp).height(26.dp).clip(RoundedCornerShape(13.dp))
                .background(if (checked) p.leaf else p.line)
        ) {
            Box(
                Modifier.padding(top = 3.dp, start = if (checked) 21.dp else 3.dp).size(20.dp)
                    .clip(CircleShape).background(if (checked) p.onLeaf else p.surface)
            )
        }
    }
}

@Composable
private fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    val p = Kasku.palette
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(9.dp))
                .background(if (danger) p.danger.copy(alpha = .1f) else p.surfaceAlt),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, Modifier.size(17.dp), tint = if (danger) p.danger else p.inkSoft) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = if (danger) p.danger else p.ink)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    val p = Kasku.palette
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
    }
}

@Composable
private fun AddUserDialog(vm: AppViewModel, onClose: () -> Unit) {
    val p = Kasku.palette
    var name by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("KASIR") }
    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(20.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(330.dp).imePadding().verticalScroll(rememberScrollState())) {
                Text("Pengguna baru", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text("Kasir punya akses jualan, owner bisa semuanya.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.height(14.dp))
                KaskuField(name, { name = it }, "Nama")
                Spacer(Modifier.height(10.dp))
                KaskuField(
                    pin, { v -> pin = v.filter { it.isDigit() }.take(6) }, "PIN (4-6 angka)",
                    keyboardType = KeyboardType.NumberPassword,
                    visualTransformation = PasswordVisualTransformation(),
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuChip("Kasir", role == "KASIR") { role = "KASIR" }
                    KaskuChip("Owner", role == "OWNER") { role = "OWNER" }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onClose, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Tambah", {
                        if (name.isNotBlank() && pin.length in 4..6) { vm.addUser(name.trim(), pin, role); onClose() }
                    }, Modifier.weight(1.2f))
                }
            }
        }
    }
}

@Composable
private fun RestoreDialog(onCancel: () -> Unit, onConfirm: () -> Unit) {
    val p = Kasku.palette
    Dialog(onDismissRequest = onCancel) {
        Surface(shape = RoundedCornerShape(20.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(330.dp)) {
                Text("Pulihkan backup?", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Text(
                    "Semua data saat ini akan diganti isi file backup. Kamu akan diminta masuk lagi setelahnya.",
                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onCancel, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Pulihkan", onConfirm, Modifier.weight(1.2f), tone = ButtonTone.Tomato)
                }
            }
        }
    }
}

@Composable
private fun ResetDialog(onCancel: () -> Unit, onConfirm: () -> Unit) {
    val p = Kasku.palette
    var confirm by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onCancel) {
        Surface(shape = RoundedCornerShape(20.dp), color = p.bg) {
            Column(Modifier.padding(20.dp).width(330.dp)) {
                Text("Hapus semua data", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Text(
                    "Produk, transaksi, shift, dan pelanggan akan hilang. Ketik HAPUS untuk melanjutkan.",
                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                )
                Spacer(Modifier.height(12.dp))
                KaskuField(confirm, { confirm = it.uppercase().take(6) }, "Konfirmasi", placeholder = "HAPUS")
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onCancel, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Hapus", onConfirm, Modifier.weight(1f), enabled = confirm == "HAPUS", tone = ButtonTone.Tomato)
                }
            }
        }
    }
}

@Composable
fun ImportScreen(vm: AppViewModel) {
    val p = Kasku.palette
    val context = LocalContext.current
    var result by remember { mutableStateOf<String?>(null) }
    var errors by remember { mutableStateOf<List<String>>(emptyList()) }

    fun read(uri: android.net.Uri, isProduct: Boolean) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: return
            val r = if (isProduct) vm.repo.importProductsCsv(text) else vm.repo.importCustomersCsv(text)
            vm.refreshCatalog(); vm.refreshCustomers()
            result = "${r.inserted} baru, ${r.updated} diperbarui."
            errors = r.errors
        }.onFailure { result = "Gagal: ${it.message}"; errors = emptyList() }
    }

    val pickProduct = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { read(it, true) }
    }
    val pickCustomer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { read(it, false) }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TopBar("Impor data", subtitle = "Dari file CSV", onBack = { vm.back() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("PRODUK", style = MaterialTheme.typography.labelSmall, color = p.tomato)
                    Text("Kolom yang dibaca", style = MaterialTheme.typography.titleLarge, color = p.ink)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "nama, kategori, harga, modal, stok, min_stok, satuan, barcode",
                        fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = p.inkSoft,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Pemisah koma atau titik koma. Baris pertama harus header.",
                        style = MaterialTheme.typography.bodySmall, color = p.muted,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KaskuButton("Pilih CSV produk", { pickProduct.launch(arrayOf("text/*", "text/csv", "application/vnd.ms-excel", "*/*")) }, Modifier.weight(1.3f), icon = Icons.Outlined.Upload)
                        KaskuButton("Template", {
                            context.shareText(
                                "nama,kategori,harga,modal,stok,min_stok,satuan,barcode\n" +
                                    "Es Kopi Susu,Minuman,18000,7000,50,10,pcs,\n" +
                                    "Roti Bakar,Makanan,15000,6000,20,5,pcs,",
                                "Template produk Kasku",
                            )
                        }, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            PaperCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("PELANGGAN", style = MaterialTheme.typography.labelSmall, color = p.tomato)
                    Text("Kolom yang dibaca", style = MaterialTheme.typography.titleLarge, color = p.ink)
                    Spacer(Modifier.height(6.dp))
                    Text("nama, telepon, catatan", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = p.inkSoft)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KaskuButton("Pilih CSV pelanggan", { pickCustomer.launch(arrayOf("text/*", "text/csv", "application/vnd.ms-excel", "*/*")) }, Modifier.weight(1.3f), icon = Icons.Outlined.Upload)
                        KaskuButton("Template", {
                            context.shareText(
                                "nama,telepon,catatan\nBudi,08123456789,langganan kopi",
                                "Template pelanggan Kasku",
                            )
                        }, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    }
                }
            }
            if (result != null) {
                Spacer(Modifier.height(14.dp))
                Surface(shape = RoundedCornerShape(14.dp), color = p.leaf.copy(alpha = .1f), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Hasil impor", style = MaterialTheme.typography.titleSmall, color = p.leaf)
                        Text(result!!, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
                        errors.take(5).forEach {
                            Text("• $it", style = MaterialTheme.typography.labelSmall, color = p.danger)
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}


@Composable
private fun RenameUserDialog(vm: AppViewModel, user: com.zanqy.kasku.data.User, onClose: () -> Unit) {
    val p = Kasku.palette
    var name by remember(user.id) { mutableStateOf(user.name) }
    var pin by remember(user.id) { mutableStateOf("") }
    var pin2 by remember(user.id) { mutableStateOf("") }
    var err by remember(user.id) { mutableStateOf<String?>(null) }
    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(20.dp), color = p.bg) {
            Column(
                Modifier.padding(20.dp).width(330.dp).imePadding()
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Ubah pengguna", style = MaterialTheme.typography.headlineSmall, color = p.ink)
                Text(
                    if (user.role == "OWNER") "Owner" else "Kasir",
                    style = MaterialTheme.typography.labelSmall, color = p.muted,
                )
                Spacer(Modifier.height(14.dp))
                KaskuField(name, { name = it }, "Nama")
                Spacer(Modifier.height(12.dp))
                Text(
                    "PIN baru (opsional)", style = MaterialTheme.typography.labelSmall,
                    color = p.muted, modifier = Modifier.padding(bottom = 6.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuField(
                        pin, { v -> if (v.length <= 6 && v.all { it.isDigit() }) pin = v },
                        "PIN baru", Modifier.weight(1f), placeholder = "4-6 angka",
                        keyboardType = KeyboardType.NumberPassword,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                    KaskuField(
                        pin2, { v -> if (v.length <= 6 && v.all { it.isDigit() }) pin2 = v },
                        "Ulangi", Modifier.weight(1f), placeholder = "4-6 angka",
                        keyboardType = KeyboardType.NumberPassword,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
                if (err != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(err ?: "", style = MaterialTheme.typography.bodySmall, color = p.danger)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KaskuButton("Batal", onClose, Modifier.weight(1f), tone = ButtonTone.Ghost)
                    KaskuButton("Simpan", {
                        if (pin.isNotEmpty()) {
                            when {
                                pin.length < 4 -> err = "PIN minimal 4 angka."
                                pin != pin2 -> err = "PIN dan konfirmasi belum sama."
                                else -> {
                                    vm.renameUser(user.id, name)
                                    vm.changePin(user.id, pin)
                                    onClose()
                                }
                            }
                        } else {
                            vm.renameUser(user.id, name)
                            onClose()
                        }
                    }, Modifier.weight(1.2f))
                }
            }
        }
    }
}
