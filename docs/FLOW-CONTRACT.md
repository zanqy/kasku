# Flow Contract - Kasku 1.1 (parity gelombang 1)

Status: approved (user: "Go aja, kerjain aja teros")
Target: Kasku 1.1, kompatibel dengan data 1.0.2. Semua data lama dipertahankan.

## Alur inti

| ID | Alur | Entry | Langkah | Sukses | Gagal + pulih | Back/exit | Data berubah |
|---|---|---|---|---|---|---|---|
| SALE-01 | Jual produk biasa | Kasir | pilih produk -> sheet jumlah -> tambah -> bayar | transaksi PAID, struk | stok kurang ditolak, uang kurang ditolak | back ke Kasir | transactions, items, stock_moves, open_orders |
| SALE-02 | Jual produk add-on | Kasir | pilih produk -> pilih modifier wajib -> sheet -> tambah -> bayar | item menyimpan modifier | grup wajib kosong: tombol Tambah mati | batal kembali ke Kasir | transaction_items.modifiers_json |
| SALE-03 | Diskon/catatan per item | Keranjang | ketuk item -> ubah qty/diskon/catatan -> simpan | total berubah, tercetak di struk | diskon tidak boleh negatif/melebihi harga | simpan kembali ke keranjang | cart line, transaction_items |
| SALE-04 | Simpan open bill | Kasir | keranjang -> Simpan -> isi meja/catatan | open order tersimpan, keranjang kosong | keranjang kosong ditolak | tetap di Kasir | open_orders, open_order_items |
| SALE-05 | Buka open bill | Kasir | ikon keranjang -> Pesanan Terbuka -> Tambah / Bayar | keranjang terisi item order | order sudah lunas tidak muncul | back ke Kasir | open_orders status |
| SALE-06 | Bayar open bill | Pesanan Terbuka | Bayar -> Checkout -> Simpan Pembayaran | transaksi PAID, open order ditutup | batal tetap di Checkout | kembali Kasir | transactions, open_orders |
| SALE-07 | Harga per tipe | Kasir/Checkout | ubah chip Dine-in/Take Away/Delivery | total pakai harga tipe | harga tipe kosong pakai harga utama | - | cart, transactions.order_type |
| SALE-08 | Metode bayar | Checkout | pilih metode aktif; bon wajib pelanggan | transaksi tersimpan | metode nonaktif/terhapus tidak muncul | - | transactions.method, debts |
| SHIFT-01 | Pengeluaran | More -> Pengeluaran | nominal, kategori, metode, potong kas shift -> simpan | expense tercatat | nominal 0 ditolak | kembali daftar | expenses, expected cash shift |
| SHIFT-02 | Tutup kasir | Shift | uang fisik -> tutup | variance tersimpan | pengeluaran tunai mengurangi expected | tetap di Shift | shifts |
| RES-01 | Reservasi | More -> Reservasi | isi nama, tanggal, jam, tamu, meja -> simpan | status Menunggu | nama/tanggal wajib | daftar | reservations |
| RES-02 | Ubah status | Reservasi | Konfirmasi -> Tamu Datang -> Selesai / Batalkan | status berubah | aksi tidak sesuai status ditolak | daftar | reservations.status |

## State matrix layar

| Layar | Kosong | Loading | Isi | Error | Offline | Keyboard |
|---|---|---|---|---|---|---|
| Kasir | empty state produk + keranjang kosong | tidak ada (lokal) | grid + cart | stok kurang/snackbar | jalan penuh | cari tetap bisa |
| Sheet Produk | - | - | qty + modifier + subtotal | grup wajib belum lengkap | jalan | nama dibaca |
| Pesanan Terbuka | "Belum ada pesanan" | - | daftar + aksi | order hilang | jalan | cari |
| Checkout | redirect Kasir | - | form pembayaran | uang kurang/bon tanpa pelanggan | jalan | scroll |
| Pengeluaran | empty state | - | daftar + total | nominal 0 | jalan | form scroll |
| Reservasi | "Belum ada reservasi" | - | kartu status | nama kosong | jalan | form scroll |
| Metode Pembayaran | - | - | daftar toggle | - | jalan | - |
| Pengaturan Struk | - | - | preview + toggle | - | jalan | - |

## Logic contract

- Uang tetap Long rupiah. Qty Double.
- Harga satuan = harga utama untuk DINE_IN; price_takeaway/price_delivery bila diisi.
- Modifier: total tambahan per unit = sum(option.price); wajib dipenuhi untuk grup required; multi memakai max_select (0 = bebas).
- Cart line identity = lineId; dua baris produk sama dengan modifier berbeda tidak boleh tergabung.
- Subtotal = sum(unit_price x qty). Diskon item = sum(line.discount). Diskon transaksi dihitung dari subtotal - diskon item. Pajak dari subtotal - total diskon. Pembulatan tetap ke 100 bila aktif.
- createSale dan totals() harus memakai fungsi hitung yang sama.
- Stok: hanya produk track_stock yang berkurang; produk non-stok tampil "Unlimited".
- Open bill: Simpan membuat open_orders + items; Bayar dari Pesanan Terbuka memuat order ke keranjang dan checkout menutup order.
- Pengeluaran: bila deduct_shift=1 dan method=CASH, kurangi expected cash shift yang sedang buka.
- Android minimum tetap API 26/27; tidak boleh memakai UPSERT SQLite.

## Non-goals gelombang ini

- Batch/expiry, supplier, bahan baku, paket/bundle, varian, pre-order, promo, loyalty, printer fisik, cloud sync, lisensi.
- 7 modul tanpa foto dan 17 laporan belum difoto tetap dikerjakan setelah gelombang ini, bukan dibatalkan.
