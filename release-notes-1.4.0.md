Kasku 1.4.0 - pembelian stok dari supplier.

Baru di 1.4.0:
- Menu Pembelian (di Menu Lain): daftar pembelian berisi kode, supplier, tanggal, total, item, dan catatan.
- Catat Pembelian: isi supplier, catatan, lalu Tambah item (pilih produk, jumlah, harga beli, nomor batch, expired). Bisa banyak item dalam satu pembelian.
- Simpan Pembelian menambah stok produk, memperbarui harga modal (HPP) bila harga beli diisi, membuat batch baru, dan mencatat stock_moves bertipe PURCHASE dengan batch_id.
- Total pembelian dihitung dari jumlah x harga beli per item.
- Database v6 otomatis; data 1.3.0 tetap aman; query kompatibel Android 8.x.

Gelombang berikutnya: paket/bundle, purchase order & hutang supplier, bahan baku, promo, printer Bluetooth, cloud.

APK ditandatangani debug key untuk pemakaian pribadi. Minimal Android 8.0.
