# Kasku

Kasir pribadi untuk Android. Offline-first: semua produk, transaksi, stok, shift, dan laporan disimpan di perangkat, tanpa akun dan tanpa server.

Dibangun dari nol dengan Kotlin + Jetpack Compose. Bukan salinan kode atau aset aplikasi lain.

## Fitur 1.0

- **Setup & login PIN** - owner/kasir, PIN 4-6 digit, sesi di perangkat.
- **Kasir** - grid produk, pencarian, kategori, tipe pesanan (makan di tempat / dibungkus / diantar), keranjang, diskon transaksi, pajak opsional, pembulatan ke 100.
- **Pembayaran** - tunai, QRIS, transfer, bon; numpad, uang pas, kembalian; split pembayaran belum ada di 1.0.
- **Struk** - tampilan struk thermal 58mm, stempel LUNAS, bagikan teks ke WhatsApp/aplikasi lain.
- **Produk** - tambah/ubah/arsip, kategori, harga jual & modal, margin otomatis, stok & minimum stok, barcode (ketik), riwayat stok.
- **Stok** - penyesuaian dengan alasan, riwayat pergerakan, filter menipis/habis.
- **Transaksi** - riwayat per periode, detail, refund penuh (stok kembali), bagikan struk.
- **Laporan** - pendapatan, transaksi, item, laba kotor, tren harian, produk terlaris, kategori, metode bayar; bagikan ringkasan.
- **Pelanggan** - data kontak, total belanja, bon/piutang, pembayaran bon bertahap.
- **Shift** - buka/tutup, modal awal, kas seharusnya, selisih, riwayat shift.
- **Pengguna** - tambah owner/kasir, ubah nama.
- **Data** - backup/restore JSON, impor produk & pelanggan dari CSV, reset data dengan konfirmasi.
- **Tablet + HP** - sidebar di tablet, bottom bar + keranjang layar penuh di HP.

## Tampilan

| Setup | Produk | Kasir (HP) |
|---|---|---|
| ![Setup](docs/screenshot-setup.png) | ![Produk](docs/screenshot-produk.png) | ![Kasir HP](docs/screenshot-kasir-hp.png) |

![Menu lain](docs/screenshot-menu-lain.png)

## Pasang

1. Unduh `app-release.apk` dari halaman Releases.
2. Izinkan "instal dari sumber tidak dikenal" untuk file manager/browser.
3. Buka aplikasi, isi nama toko, nama, dan PIN.

Minimal Android 8.0 (API 26).

## Impor CSV

Produk:

```csv
nama,kategori,harga,modal,stok,min_stok,satuan,barcode
Es Kopi Susu,Minuman,18000,7000,50,10,pcs,
Roti Bakar,Makanan,15000,6000,20,5,pcs,
```

Pelanggan:

```csv
nama,telepon,catatan
Budi,08123456789,langganan kopi
```

Pemisah koma atau titik koma. Baris pertama wajib header. Impor lewat **Pengaturan - Data - Impor produk / pelanggan**.

## Backup

**Pengaturan - Data - Backup ke file** menyimpan seluruh database + pengaturan sebagai JSON. Simpan file di luar perangkat. Restore mengganti data saat ini dan meminta login ulang.

## Arsitektur

- Kotlin, Jetpack Compose, Material 3 dengan design system sendiri (bone/leaf/tomato).
- SQLiteOpenHelper + DAO tulis tangan, tanpa ORM. Uang disimpan sebagai `Long` rupiah.
- Stok berbasis ledger: setiap perubahan dicatat di `stock_moves`, nilai stok dihitung ulang saat penyesuaian.
- Navigasi state machine kecil (`Page` sealed interface + back stack), satu `AppViewModel`.
- Tanpa internet, tanpa analytics, tanpa iklan.

```
app/src/main/java/com/zanqy/kasku/
├── AppViewModel.kt        state aplikasi + aksi
├── data/                  model, database, repo, prefs
├── ui/                    theme, komponen, layar
└── util/                  format, CSV, struk, share
```

## Roadmap menuju parity penuh

- [ ] Varian & modifier produk
- [ ] Paket/bundle
- [ ] Pre-order, reservasi meja, open bill
- [ ] Supplier, PO, penerimaan barang, konsinyasi
- [ ] Printer Bluetooth ESC/POS (struk, KOT, label)
- [ ] Cloud sync multi-HP
- [ ] Lisensi & langganan
- [ ] Laporan lengkap (P&L, COGS, pajak, RFM)
- [ ] Impor backup `.kasgo`

## Privasi

Semua data lokal. Tidak ada koneksi jaringan yang dibuat aplikasi versi ini. Backup hanya keluar perangkat jika kamu membagikannya sendiri.

## Lisensi

Penggunaan pribadi. Tidak dipublikasikan ke Play Store.
