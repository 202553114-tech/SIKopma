# Hari 4 - Transaksi

## Yang dikerjakan
- Menguji nota baru (pelanggan umum dan anggota), batas item, stok, dan pembatalan nota

## Yang dipelajari
- Transaksi JDBC: setAutoCommit(false), commit, dan rollback di PenjualanService
- Header dan detail nota disimpan dalam satu transaksi; bila stok kurang, semua dibatalkan
- Stok dikurangi atomik dengan UPDATE ... WHERE stok >= ?
- Polymorphism: total dan diskon dihitung tanpa instanceof (hitungSubtotal dan hitungDiskon di-override)
- Association, aggregation, dan composition: Penjualan - Kasir, Pelanggan, DetailPenjualan
- Pembatalan nota mengembalikan stok

## Hasil uji
- Diskon anggota 10%, stok tidak cukup (rollback), batas 5 jenis umum, pembatalan: sesuai harapan
