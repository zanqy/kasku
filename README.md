# Kasku

Kasir pribadi untuk Android. Offline-first: semua produk, transaksi, stok, shift, dan laporan disimpan di perangkat, tanpa akun dan tanpa server.

Dibangun dari nol dengan Kotlin + Jetpack Compose. Bukan salinan kode atau aset aplikasi lain.

## Fitur 1.1.0

- **Setup & login PIN** - owner/kasir, PIN 4-6 digit, sesi di perangkat.
- **Kasir** - grid produk, pencarian, kategori, tipe pesanan, sheet produk dengan jumlah, modifier/add-on (wajib, pilih 1, multi, tambah harga), harga per tipe pesanan, diskon item + catatan item, diskon transaksi, pajak, pembulatan ke 100.
- **Open bill** - Simpan pesanan dengan nomor meja, daftar Pesanan Terbuka, Tambah/Bayar/Batalkan, order ditutup otomatis saat dibayar.
- **Pembayaran** - tunai, QRIS, transfer, bon; metode bisa ditambah/dinonaktifkan; numpad, uang pas, kembalian.
- **Struk** - tampilan struk thermal 58mm/80mm, Pengaturan Struk (logo, alamat, kasir, diskon, pembayaran, footer, auto cut), stempel LUNAS, bagikan teks.
- **Produk** - tambah/ubah/arsip, kategori, harga jual & modal, harga Take Away/Delivery, toggle Tanpa Stok, Qty Desimal, Add-on/Modifier + grup, barcode, stok & minimum, riwayat stok.
- **Stok** - tambah stok dengan batch, expired, supplier, harga beli; penjualan memakai batch FEFO; penyesuaian dengan alasan, riwayat pergerakan, filter menipis/habis.
- **Pre-order** - pesanan ambil dengan nama, HP, tanggal/jam; daftar status, proses ke kasir, selesai otomatis saat dibayar.
- **Pembelian** - catat belanja stok dari supplier: banyak item, qty, harga beli, batch, expired; stok, HPP, dan batch langsung bertambah; riwayat pembelian.
- **Laporan Pro** - laba rugi, arus kas, pajak, tipe pesanan, add-on, best & worst.
- **Transaksi** - riwayat per periode, detail, refund penuh (stok kembali), bagikan struk.
- **Laporan** - pendapatan, transaksi, item, laba kotor, tren harian, produk terlaris, kategori, metode bayar; bagikan ringkasan.
- **Pelanggan** - data kontak, total belanja, bon/piutang, pembayaran bon bertahap.
- **Shift** - buka/tutup, modal awal, kas seharusnya dikurangi pengeluaran tunai, selisih, riwayat shift.
- **Pengeluaran** - kategori, nominal, metode, catatan, potong kas shift.
- **Reservasi** - nama, HP, tanggal, jam, tamu, meja; status Menunggu -> Dikonfirmasi -> Duduk -> Selesai/Batal.
- **Metode pembayaran** - kelola daftar metode aktif/nonaktif.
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

- [x] Modifier/add-on produk
- [x] Batch, expired, supplier di Tambah Stok
- [x] Varian produk (harga, modal, stok per varian; wajib pilih di kasir; ikut open bill, pre-order, refund)
- [ ] Paket/bundle
- [x] Open bill / pesanan terbuka
- [x] Reservasi meja
- [x] Pre-order
- [x] Pembelian stok & supplier sederhana (batch, expired, update HPP)
- [ ] Purchase order, konsinyasi, hutang supplier
- [ ] Printer Bluetooth ESC/POS (struk, KOT, label)
- [ ] Cloud sync multi-HP
- [ ] Lisensi & langganan
- [x] Pengeluaran + potong kas shift
- [x] Laporan pro (laba rugi, arus kas, pajak, tipe, add-on, best & worst)
- [ ] Laporan lengkap lainnya (RFM, produk belum terjual detail, dll)
- [ ] Impor backup `.kasgo`

## Privasi

Semua data lokal. Tidak ada koneksi jaringan yang dibuat aplikasi versi ini. Backup hanya keluar perangkat jika kamu membagikannya sendiri.

## Lisensi

Penggunaan pribadi. Tidak dipublikasikan ke Play Store.
