# Hari 3 - CRUD Produk

## Yang dikerjakan
- Menguji form Produk: simpan, ubah, hapus, cari, filter jenis
- Menguji validasi kode duplikat, harga, dan stok

## Yang dipelajari
- Inheritance dan polymorphism pada Produk (ProdukSatuan dan ProdukTimbang)
- Encapsulation: atribut private, setter menolak stok negatif dan harga 0
- Validasi angka di Validasi.parseLong/parseDouble agar pesan error ramah
- Kode produk disimpan huruf besar dan dicek duplikat sebelum INSERT
- Produk yang sudah dipakai di nota tidak bisa dihapus (foreign key)

## Hasil uji
- Kode duplikat, stok negatif, harga bukan angka, filter TIMBANG: sesuai harapan
