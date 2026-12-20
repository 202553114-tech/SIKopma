# Hari 2 - CRUD Pelanggan

## Yang dikerjakan
- Menjalankan sql/kopma.sql dan mengatur db.properties
- Menguji form Pelanggan: simpan, ubah, hapus, cari, filter jenis

## Yang dipelajari
- Alur form -> DAO -> database: form hanya memanggil PelangganDao, tidak berisi SQL
- Dao<T> sebagai kontrak umum (simpan, ubah, hapus, cariSemua)
- PreparedStatement mencegah SQL injection dan memudahkan pengisian parameter
- Overloading: cari(kata) dan cari(kata, jenis)
- Validasi di setter model (nama kosong ditolak lewat IllegalArgumentException)
- Cek NIM ganda sebelum INSERT dan pesan ramah saat pelanggan tidak bisa dihapus (foreign key)

## Hasil uji
- Simpan valid, nama kosong, NIM ganda, pencarian: sesuai harapan
