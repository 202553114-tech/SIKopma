# SIKopma — Sistem Informasi Kasir Koperasi Mahasiswa

UAS Praktek PBO (SOB213) — varian digit akhir NIM 4 (Kasir koperasi mahasiswa).
Java 17+, MySQL 8 (InnoDB), JDBC `mysql-connector-j`, GUI Swing, laporan OpenPDF + `JTable.print()`.

## Struktur
- `src/main/java/kopma/model`   : Pelanggan (abstract) → Umum, AnggotaKoperasi; Produk (abstract) → ProdukSatuan, ProdukTimbang; Kasir; Penjualan; DetailPenjualan
- `src/main/java/kopma/dao`     : `Dao<T>`, PelangganDao, ProdukDao, PenjualanDao, KasirDao, LaporanDao
- `src/main/java/kopma/service` : PenjualanService (transaksi + aturan bisnis), LaporanService, DataLaporan
- `src/main/java/kopma/view`    : LoginForm, MenuUtama, FormPelanggan, FormProduk, FormTransaksi, FormLaporan, LaporanDialog
- `src/main/java/kopma/util`    : Koneksi, Validasi, Format, PdfExporter
- `src/test/java/kopma`         : UjiBlackBox (18 kasus uji), CetakLaporanContoh
- `sql/kopma.sql`               : DDL 5 tabel + data contoh

## Cara menjalankan
1. Pastikan MySQL aktif, lalu muat script: `mysql -u root -p < sql/kopma.sql`
2. Sesuaikan `src/main/resources/db.properties` (url, user, password).
3. Jalankan GUI: `mvn compile exec:java`  (atau jalankan `kopma.Main` dari VS Code).
4. Demo polymorphism di konsol (tanpa DB): `mvn -q compile exec:java -Dexec.args=demo`
5. Login contoh: `admin` / `admin123` atau `kasir1` / `kasir123`.

Konfigurasi alternatif: `-Ddb.config=/path/ke/db.properties`.

## Aturan bisnis (lewat overriding)
| Class | Batas jenis produk/nota | Diskon |
|---|---|---|
| Umum | 5 | 0 |
| AnggotaKoperasi | 10 | 10% (maks Rp25.000) |

| Class | Harga |
|---|---|
| ProdukSatuan | harga × jumlah (pcs, bulat) |
| ProdukTimbang | harga × kg, dibulatkan Rp100; minimal 0,1 kg |
