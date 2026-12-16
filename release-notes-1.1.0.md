Kasku 1.1.0 - gelombang parity pertama: modifier, open bill, diskon item, pengeluaran, reservasi.

Baru di 1.1.0:
- Produk: harga Take Away dan Delivery terpisah, toggle Tanpa Stok, Qty Desimal, Add-on/Modifier, dan pilih grup add-on yang dipakai.
- Kasir: sheet produk dengan jumlah, modifier wajib / pilih 1 / multi pilih dengan tambahan harga, badge ADD ON, harga mengikuti tipe pesanan.
- Keranjang: tiap kombinasi modifier jadi baris sendiri; ketuk item untuk ubah qty, diskon item, dan catatan item. Diskon item dan diskon pesanan dihitung terpisah.
- Struk: menampilkan modifier, diskon item, dan catatan; mengikuti Pengaturan Struk.
- Open bill: tombol Simpan menyimpan pesanan (nomor meja, catatan). Daftar Pesanan Terbuka punya aksi Tambah, Bayar, Batalkan; open bill ditutup otomatis saat dibayar.
- Metode Pembayaran: bisa tambah dan nonaktifkan. Checkout mengambil daftar metode aktif; Cash jadi default.
- Pengaturan Struk: preview 58/80mm, toggle logo, alamat, kasir, diskon, pembayaran, footer, auto cut, teks footer.
- Pengeluaran: kategori, nominal cepat, keterangan, metode, catatan, dan opsi Potong dari kas shift. Expected kas shift berkurang sesuai pengeluaran tunai.
- Tutup Kasir: tombol baru aktif setelah uang fisik diisi; selisih dihitung dari expected yang sudah memperhitungkan pengeluaran.
- Reservasi: daftar dan form (tanggal, jam, tamu, meja, catatan); status Menunggu -> Dikonfirmasi -> Duduk -> Selesai / Batal.
- Menu Lain di tablet dan HP sekarang memuat Struk, Pembayaran, Pengeluaran, Reservasi.
- Database naik ke v2 otomatis; data 1.0.2 tetap aman; query tetap kompatibel Android 8.x.

Gelombang berikutnya yang gw lanjutin: batch/expiry, varian, paket/bundle, pre-order, supplier/bahan baku/pembelian, promo, printer fisik, cloud, dan laporan lengkap.

APK ditandatangani debug key untuk pemakaian pribadi. Minimal Android 8.0.
