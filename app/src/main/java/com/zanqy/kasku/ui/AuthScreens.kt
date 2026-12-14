package com.zanqy.kasku.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Lock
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zanqy.kasku.AppViewModel
import com.zanqy.kasku.data.User
import com.zanqy.kasku.util.greeting

@Composable
fun SetupScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var store by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    SystemBars(darkIcons = false, statusColor = p.leaf)
    BoxWithConstraints(Modifier.fillMaxSize().background(p.bg)) {
        val wide = maxWidth >= 600.dp
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                BrandPanel(Modifier.weight(0.9f).fillMaxHeight(), "Buku kas yang rapi, dari hari pertama.")
                Column(
                    Modifier.weight(1.1f).fillMaxHeight().verticalScroll(rememberScrollState()).imePadding()
                        .statusBarsPadding().padding(horizontal = 32.dp, vertical = 32.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    SetupForm(store, { store = it }, owner, { owner = it }, pin, { pin = it }, pin2, { pin2 = it },
                        address, { address = it }, error) {
                        if (store.isBlank() || owner.isBlank()) { error = "Nama toko dan nama kamu wajib diisi."; return@SetupForm }
                        if (pin.length < 4) { error = "PIN minimal 4 angka."; return@SetupForm }
                        if (pin != pin2) { error = "PIN dan konfirmasi belum sama."; return@SetupForm }
                        vm.setup(store.trim(), owner.trim(), pin, address.trim(), "")
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding()) {
                PhoneBrandHeader()
                Column(Modifier.padding(horizontal = 22.dp, vertical = 22.dp)) {
                    Text("Mulai buku kasmu.", style = MaterialTheme.typography.headlineMedium, color = p.ink)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Isi sekali saja. Setelah ini kamu langsung bisa jualan.",
                        style = MaterialTheme.typography.bodySmall, color = p.muted,
                    )
                    Spacer(Modifier.height(20.dp))
                    SetupForm(store, { store = it }, owner, { owner = it }, pin, { pin = it }, pin2, { pin2 = it },
                        address, { address = it }, error) {
                        if (store.isBlank() || owner.isBlank()) { error = "Nama toko dan nama kamu wajib diisi."; return@SetupForm }
                        if (pin.length < 4) { error = "PIN minimal 4 angka."; return@SetupForm }
                        if (pin != pin2) { error = "PIN dan konfirmasi belum sama."; return@SetupForm }
                        vm.setup(store.trim(), owner.trim(), pin, address.trim(), "")
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupForm(
    store: String, onStore: (String) -> Unit,
    owner: String, onOwner: (String) -> Unit,
    pin: String, onPin: (String) -> Unit,
    pin2: String, onPin2: (String) -> Unit,
    address: String, onAddress: (String) -> Unit,
    error: String?,
    onSubmit: () -> Unit,
) {
    val p = Kasku.palette
    Column(Modifier.widthIn(max = 440.dp)) {
        Text("PENGATURAN AWAL", style = MaterialTheme.typography.labelSmall, color = p.tomato)
        Spacer(Modifier.height(8.dp))
        Text("Kenalan dulu.", style = MaterialTheme.typography.displaySmall, color = p.ink)
        Spacer(Modifier.height(6.dp))
        Text(
            "Data disimpan di perangkat ini. Tidak perlu internet, tidak perlu daftar.",
            style = MaterialTheme.typography.bodyMedium, color = p.muted,
        )
        Spacer(Modifier.height(24.dp))
        KaskuField(store, onStore, "Nama toko / warung", placeholder = "Contoh: Warung Bu Tini")
        Spacer(Modifier.height(14.dp))
        KaskuField(owner, onOwner, "Nama kamu", placeholder = "Nama pemilik")
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KaskuField(
                pin, { v -> if (v.length <= 6 && v.all { it.isDigit() }) onPin(v) },
                "PIN", Modifier.weight(1f), placeholder = "4-6 angka",
                keyboardType = KeyboardType.NumberPassword,
                visualTransformation = PasswordVisualTransformation(),
            )
            KaskuField(
                pin2, { v -> if (v.length <= 6 && v.all { it.isDigit() }) onPin2(v) },
                "Ulangi PIN", Modifier.weight(1f), placeholder = "4-6 angka",
                keyboardType = KeyboardType.NumberPassword,
                visualTransformation = PasswordVisualTransformation(),
            )
        }
        Spacer(Modifier.height(14.dp))
        KaskuField(address, onAddress, "Alamat (opsional)", placeholder = "Muncul di struk")
        AnimatedVisibility(error != null) {
            Text(
                error ?: "", style = MaterialTheme.typography.bodySmall, color = p.danger,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        Spacer(Modifier.height(22.dp))
        KaskuButton("Buka Kasku", onSubmit, Modifier.fillMaxWidth(), icon = Icons.Outlined.Check)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lock, null, Modifier.size(13.dp), tint = p.muted)
            Spacer(Modifier.width(6.dp))
            Text("PIN dipakai untuk membuka kasir.", style = MaterialTheme.typography.labelSmall, color = p.muted)
        }
    }
}

@Composable
private fun BrandPanel(modifier: Modifier = Modifier, headline: String) {
    val p = Kasku.palette
    Box(modifier.background(p.leaf)) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = .05f), radius = size.minDimension * .52f, center = Offset(size.width * .9f, size.height * .12f))
            drawCircle(Color.White.copy(alpha = .04f), radius = size.minDimension * .34f, center = Offset(size.width * .1f, size.height * .92f))
        }
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(38.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(36.dp, onLeaf = false)
                Spacer(Modifier.width(10.dp))
                Text("Kasku.", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = p.onLeaf)
            }
            Column {
                Text(
                    headline,
                    fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    fontSize = 38.sp, lineHeight = 42.sp, letterSpacing = (-0.8).sp,
                    color = p.onLeaf,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "Jualan, stok, shift, dan laporan. Semua di satu meja.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.onLeaf.copy(alpha = .78f),
                )
                Spacer(Modifier.height(30.dp))
                ReceiptDoodle()
            }
            Text(
                "KASKU · KASIR PRIBADI",
                style = MaterialTheme.typography.labelSmall, color = p.onLeaf.copy(alpha = .5f),
            )
        }
    }
}

@Composable
private fun ReceiptDoodle() {
    val p = Kasku.palette
    Surface(
        shape = RoundedCornerShape(6.dp), color = p.onLeaf.copy(alpha = .96f),
        modifier = Modifier.width(190.dp).height(128.dp),
    ) {
        Canvas(Modifier.fillMaxSize().padding(14.dp)) {
            val line = Color(0xFF16211C)
            fun dashed(y: Float) {
                var x = 0f
                while (x < size.width) {
                    drawLine(line.copy(alpha = .35f), Offset(x, y), Offset((x + 6f).coerceAtMost(size.width), y), strokeWidth = 1.4f)
                    x += 11f
                }
            }
            drawRect(line, size = androidx.compose.ui.geometry.Size(size.width * .46f, 6f))
            dashed(size.height * .28f)
            dashed(size.height * .45f)
            dashed(size.height * .62f)
            drawRect(line.copy(alpha = .55f), Offset(0f, size.height * .78f), androidx.compose.ui.geometry.Size(size.width * .68f, 4f))
            drawRect(line.copy(alpha = .55f), Offset(0f, size.height * .9f), androidx.compose.ui.geometry.Size(size.width * .38f, 4f))
            drawCircle(p.tomato, 7f, Offset(size.width - 8f, size.height * .82f))
        }
    }
}

@Composable
private fun PhoneBrandHeader() {
    val p = Kasku.palette
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            .background(p.leaf).statusBarsPadding().padding(horizontal = 22.dp, vertical = 26.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(34.dp)
                Spacer(Modifier.width(9.dp))
                Text("Kasku.", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = p.onLeaf)
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "Uang masuk,\nuang keluar,\ntercatat.",
                fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                fontSize = 30.sp, lineHeight = 33.sp, color = p.onLeaf,
            )
        }
    }
}

@Composable
fun LoginScreen(vm: AppViewModel) {
    val p = Kasku.palette
    var selected by remember { mutableStateOf<User?>(vm.users.firstOrNull()) }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    fun submit() {
        val u = selected ?: return
        if (pin.length < 4) { error = true; return }
        if (u.pin == pin) {
            vm.login(u)
        } else {
            error = true
            pin = ""
        }
    }

    SystemBars(darkIcons = false, statusColor = p.leaf)
    BoxWithConstraints(Modifier.fillMaxSize().background(p.bg)) {
        val wide = maxWidth >= 600.dp
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                BrandPanel(Modifier.weight(1f).fillMaxHeight(), "Selamat datang kembali.")
                Column(
                    Modifier.weight(1f).fillMaxHeight().padding(48.dp),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PinPad(
                        vm = vm, selected = selected, onSelect = { selected = it; pin = ""; error = false },
                        pin = pin, onPin = { if (it.length <= 6) { pin = it; error = false } },
                        error = error, onSubmit = ::submit,
                    )
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().imePadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(10.dp))
                BrandMark(54.dp)
                Spacer(Modifier.height(12.dp))
                Wordmark(26)
                Spacer(Modifier.height(4.dp))
                Text(vm.settings.storeName, style = MaterialTheme.typography.bodySmall, color = p.muted)
                Spacer(Modifier.height(28.dp))
                PinPad(
                    vm = vm, selected = selected, onSelect = { selected = it; pin = ""; error = false },
                    pin = pin, onPin = { if (it.length <= 6) { pin = it; error = false } },
                    error = error, onSubmit = ::submit,
                )
            }
        }
    }
}

@Composable
private fun PinPad(
    vm: AppViewModel,
    selected: User?,
    onSelect: (User) -> Unit,
    pin: String,
    onPin: (String) -> Unit,
    error: Boolean,
    onSubmit: () -> Unit,
) {
    val p = Kasku.palette
    val pinLength = (selected?.pin?.length ?: 4).coerceIn(4, 6)
    LaunchedEffect(pin, selected) {
        if (pin.isNotEmpty() && pin.length == pinLength) onSubmit()
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.widthIn(max = 360.dp)) {
        Text(greeting(), style = MaterialTheme.typography.labelSmall, color = p.muted)
        Spacer(Modifier.height(6.dp))
        Text(
            "Halo, ${selected?.name ?: vm.settings.storeName}.",
            style = MaterialTheme.typography.headlineMedium, color = p.ink, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text("Masukkan PIN $pinLength angka.", style = MaterialTheme.typography.bodySmall, color = p.muted)
        if (vm.users.size > 1) {
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                vm.users.filter { it.active }.forEach { u ->
                    KaskuChip(u.name, selected?.id == u.id) { onSelect(u) }
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (i in 0 until pinLength) {
                val filled = i < pin.length
                Box(
                    Modifier.size(14.dp).clip(CircleShape)
                        .background(if (filled) (if (error) p.danger else p.leaf) else p.line)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            if (error) "PIN belum cocok. Coba lagi." else " ",
            style = MaterialTheme.typography.bodySmall, color = p.danger,
        )
        Spacer(Modifier.height(10.dp))
        val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "clear", "0", "back")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            keys.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { key ->
                        PinKey(key,
                            Modifier.weight(1f),
                            onClick = {
                                when (key) {
                                    "back" -> if (pin.isNotEmpty()) onPin(pin.dropLast(1))
                                    "clear" -> onPin("")
                                    else -> onPin(pin + key)
                                }
                            }
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        KaskuButton("Masuk", onSubmit, Modifier.fillMaxWidth(), enabled = pin.length >= 4)
    }
}

@Composable
private fun PinKey(label: String, modifier: Modifier, onClick: () -> Unit) {
    val p = Kasku.palette
    Surface(
        onClick = onClick, modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(14.dp), color = p.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, p.line),
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (label) {
                "back" -> Icon(Icons.Outlined.Backspace, "Hapus", Modifier.size(20.dp), tint = p.inkSoft)
                "clear" -> Text("HAPUS", style = MaterialTheme.typography.labelSmall, color = p.tomato)
                else -> Text(
                    label, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp, color = p.ink,
                )
            }
        }
    }
}
