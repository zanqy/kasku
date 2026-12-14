Kasku 1.0.2 - perbaikan dari uji di HP Android 8.1 dan tablet.

Perbaikan utama:
- Pembayaran tidak lagi menutup aplikasi di Android 8.x. Query SQLite UPSERT diganti update + insert karena SQLite lama tidak mendukung ON CONFLICT.
- PIN: jumlah titik mengikuti panjang PIN sebenarnya (4-6 angka), langsung masuk setelah digit terakhir, dan label jelas. PIN bisa diubah dari Pengaturan, ketuk pengguna.
- Navigasi HP: bottom bar tidak lagi menutupi konten atau keranjang. Tombol Kasir bisa diketuk dari ikon maupun teks. Menu Lain sekarang halaman penuh dengan 6 kartu dan kartu data lokal, bukan sheet yang menutupi navigasi.
- Halaman detail (checkout, struk, editor) menyembunyikan bottom bar dan memberi ruang untuk navigation bar HP.
- Checkout di HP lebih lega; tombol Simpan pembayaran terlihat dan halaman bisa digulir.
- Nama pemilik di-trim, sapaan tidak kosong kalau ada spasi di depan.
- Keyboard tidak lagi menutupi field di setup, pengaturan, dan checkout.

Data lama tetap kompatibel. Minimal Android 8.0, dan alur bayar sudah diuji di Android 8.1.
