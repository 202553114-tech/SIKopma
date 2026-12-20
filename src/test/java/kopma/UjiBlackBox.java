package kopma;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import kopma.dao.KasirDao;
import kopma.dao.PelangganDao;
import kopma.dao.PenjualanDao;
import kopma.dao.ProdukDao;
import kopma.model.AnggotaKoperasi;
import kopma.model.DetailPenjualan;
import kopma.model.Kasir;
import kopma.model.Pelanggan;
import kopma.model.Penjualan;
import kopma.model.Produk;
import kopma.model.ProdukSatuan;
import kopma.model.ProdukTimbang;
import kopma.model.Umum;
import kopma.service.DataLaporan;
import kopma.service.LaporanService;
import kopma.service.PenjualanService;
import kopma.util.Koneksi;
import kopma.util.Validasi;

/**
 * Pengujian black-box (Q2) tanpa framework. Jalankan setelah sql/kopma.sql dimuat ulang.
 * Setiap kasus mencetak satu baris TSV: no, fitur, skenario, input, diharapkan, aktual, hasil.
 */
public class UjiBlackBox {
    private static int no = 0;
    private static int lulus = 0;

    private static void kasus(String fitur, String skenario, String input, String harapan, Callable<String> uji) {
        no++;
        String aktual;
        boolean ok;
        try {
            aktual = uji.call();
            ok = aktual.startsWith("OK:");
            if (ok) {
                aktual = aktual.substring(3).trim();
            }
        } catch (Exception e) {
            aktual = "Exception tak terduga: " + e;
            ok = false;
        }
        if (ok) {
            lulus++;
        }
        System.out.println(no + "\t" + fitur + "\t" + skenario + "\t" + input + "\t" + harapan + "\t" + aktual + "\t" + (ok ? "LULUS" : "GAGAL"));
    }

    private interface Aksi0 {
        void jalankan() throws Exception;
    }

    private static String pesan(Aksi0 aksi) {
        try {
            aksi.jalankan();
            return "TIDAK ADA PENOLAKAN";
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    private static double stok(String kode) throws Exception {
        try (java.sql.Connection c = Koneksi.getConnection()) {
            return new ProdukDao().cariKode(kode, c).getStok();
        }
    }

    public static void main(String[] args) throws Exception {
        PelangganDao pDao = new PelangganDao();
        ProdukDao prDao = new ProdukDao();
        PenjualanService svc = new PenjualanService();
        LaporanService lap = new LaporanService();
        Kasir kasir = new KasirDao().login("admin", "admin123");

        kasus("Login", "Password salah ditolak", "admin / salah123", "Login gagal (null)", () ->
                new KasirDao().login("admin", "salah123") == null ? "OK: Login ditolak, tidak ada kasir dikembalikan" : "Login diterima");

        kasus("Pelanggan", "Simpan anggota valid", "Rizky A, 081200000001, NIM 202553120", "Data tersimpan dan muncul saat dicari", () -> {
            pDao.simpan(new AnggotaKoperasi(0, "Rizky Aditya", "081200000001", "202553120", "Sistem Informasi"));
            return pDao.cari("Rizky").size() == 1 ? "OK: Data tersimpan, pencarian 'Rizky' menemukan 1 baris" : "Data tidak ditemukan";
        });

        kasus("Pelanggan", "Nama kosong", "Nama = (kosong)", "Ditolak dengan pesan validasi", () -> {
            String m = pesan(() -> new Umum(0, "  ", "081200000002", "Kudus"));
            return m.contains("Nama tidak boleh kosong") ? "OK: " + m : m;
        });

        kasus("Pelanggan", "NIM ganda", "NIM 202553101 (sudah dipakai Budi)", "Ditolak, NIM sudah terdaftar", () -> {
            String m = pesan(() -> pDao.simpan(new AnggotaKoperasi(0, "Orang Lain", "081200000003", "202553101", "TI")));
            return m != null && m.contains("sudah terdaftar") ? "OK: " + m : m;
        });

        kasus("Produk", "Simpan produk valid", "P010 Pensil 2B, SATUAN, 2500, stok 40", "Tersimpan dan muncul saat dicari", () -> {
            prDao.simpan(new ProdukSatuan("p010", "Pensil 2B", 2500, 40));
            return prDao.cari("P010").size() == 1 ? "OK: Produk tersimpan (kode disimpan huruf besar P010)" : "Tidak ditemukan";
        });

        kasus("Produk", "Kode duplikat", "Kode P001 (sudah ada)", "Ditolak, kode sudah dipakai", () -> {
            String m = pesan(() -> prDao.simpan(new ProdukSatuan("P001", "Duplikat", 1000, 1)));
            return m != null && m.contains("sudah dipakai") ? "OK: " + m : m;
        });

        kasus("Produk", "Stok negatif", "Stok = -5", "IllegalArgumentException: stok tidak boleh negatif", () -> {
            String m = pesan(() -> new ProdukSatuan("P011", "Uji", 1000, -5));
            return m.contains("negatif") ? "OK: " + m : m;
        });

        kasus("Produk", "Harga bukan angka", "Harga = 'abc'", "Ditolak dengan pesan angka bulat", () -> {
            String m = pesan(() -> Validasi.parseLong("abc", "Harga"));
            return m.contains("angka bulat") ? "OK: " + m : m;
        });

        kasus("Pencarian", "Cari + filter jenis (overloading)", "cari('a','TIMBANG')", "Hanya produk jenis TIMBANG", () -> {
            List<Produk> hasil = prDao.cari("a", "TIMBANG");
            boolean semuaTimbang = !hasil.isEmpty() && hasil.stream().allMatch(p -> "TIMBANG".equals(p.getJenis()));
            return semuaTimbang ? "OK: " + hasil.size() + " produk, semuanya TIMBANG" : "Hasil tidak sesuai: " + hasil.size();
        });

        final String[] notaAnggota = new String[1];
        kasus("Transaksi", "Nota anggota: diskon 10% dan stok berkurang", "Budi: Beras 2 kg + Buku 4 pcs", "Bruto 46.000, diskon 4.600, bayar 41.400; stok T001 77,5 -> 75,5; P001 97 -> 93", () -> {
            Pelanggan budi = pDao.cari("Budi").get(0);
            Produk beras = new ProdukTimbang("T001", "Beras", 14000, 1);
            Produk buku = new ProdukSatuan("P001", "Buku", 4500, 1);
            List<DetailPenjualan> d = new ArrayList<>();
            d.add(new DetailPenjualan(beras, 2));
            d.add(new DetailPenjualan(buku, 4));
            Penjualan n = svc.simpanNota(budi, kasir, d);
            notaAnggota[0] = n.getNoNota();
            boolean ok = n.getTotalBruto() == 46000 && n.getDiskon() == 4600 && n.getTotalBayar() == 41400
                    && stok("T001") == 75.5 && stok("P001") == 93;
            return (ok ? "OK: " : "SALAH: ") + n.getNoNota() + " bruto " + n.getTotalBruto() + ", diskon " + n.getDiskon()
                    + ", bayar " + n.getTotalBayar() + "; stok T001 " + stok("T001") + ", P001 " + stok("P001");
        });

        kasus("Transaksi", "Stok tidak cukup -> rollback seluruh nota", "Siti: Buku 2 pcs + Roti 1000 pcs", "Ditolak; stok Buku tidak berubah; jumlah nota tetap", () -> {
            Pelanggan siti = pDao.cari("Siti").get(0);
            int sebelum = new PenjualanDao().cariSemua().size();
            double stokBuku = stok("P001");
            List<DetailPenjualan> d = new ArrayList<>();
            d.add(new DetailPenjualan(new ProdukSatuan("P001", "Buku", 4500, 1), 2));
            d.add(new DetailPenjualan(new ProdukSatuan("P005", "Roti", 15000, 1), 1000));
            String m = pesan(() -> svc.simpanNota(siti, kasir, d));
            boolean rollback = stok("P001") == stokBuku && new PenjualanDao().cariSemua().size() == sebelum;
            return (rollback && m.contains("tidak cukup") ? "OK: " : "SALAH: ") + m + " | stok Buku tetap " + stok("P001") + ", jumlah nota tetap " + sebelum;
        });

        kasus("Transaksi", "Batas item pelanggan umum", "Siti (UMUM) beli 6 jenis produk", "Ditolak: melebihi batas maksimal 5", () -> {
            Pelanggan siti = pDao.cari("Siti").get(0);
            String[] kode = {"P001", "P002", "P003", "P004", "P005", "P010"};
            List<DetailPenjualan> d = new ArrayList<>();
            for (String k : kode) {
                d.add(new DetailPenjualan(new ProdukSatuan(k, "X", 1000, 1), 1));
            }
            String m = pesan(() -> svc.simpanNota(siti, kasir, d));
            return m.contains("maksimal 5") ? "OK: " + m : m;
        });

        kasus("Transaksi", "Jumlah desimal untuk produk satuan", "Buku Tulis jumlah 1,5", "Ditolak: harus bilangan bulat", () -> {
            String m = pesan(() -> new DetailPenjualan(new ProdukSatuan("P001", "Buku", 4500, 1), 1.5));
            return m.contains("bilangan bulat") ? "OK: " + m : m;
        });

        kasus("Transaksi", "Pembatalan nota mengembalikan stok", "Batalkan nota anggota di atas", "Status BATAL; stok T001 kembali 77,5 dan P001 kembali 97", () -> {
            svc.batalkanNota(notaAnggota[0]);
            Penjualan n = new PenjualanDao().cariNota(notaAnggota[0]);
            boolean ok = "BATAL".equals(n.getStatus()) && stok("T001") == 77.5 && stok("P001") == 97;
            return (ok ? "OK: " : "SALAH: ") + "status " + n.getStatus() + ", stok T001 " + stok("T001") + ", P001 " + stok("P001");
        });

        kasus("Laporan L1", "Bukti nota contoh", "NJ20261215-0001", "Header + 2 detail, total bayar Rp43.650", () -> {
            DataLaporan l = lap.buktiPenjualan("NJ20261215-0001");
            boolean ok = l.baris.size() == 2 && l.ringkasan.get(2).contains("Rp43.650");
            return (ok ? "OK: " : "SALAH: ") + l.baris.size() + " baris detail; " + l.ringkasan.get(2);
        });

        kasus("Laporan L1", "Nomor nota tidak ada", "NJ00000000-9999", "Pesan 'tidak ditemukan'", () -> {
            String m = pesan(() -> lap.buktiPenjualan("NJ00000000-9999"));
            return m.contains("tidak ditemukan") ? "OK: " + m : m;
        });

        kasus("Laporan L2", "Rekap periode 15-17 Des 2026", "2026-12-15 s.d. 2026-12-17", "3 pelanggan; bruto 184.500, diskon 15.450, bayar 169.050", () -> {
            DataLaporan l = lap.rekapPeriode(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 17));
            boolean ok = l.baris.size() == 3 && l.ringkasan.get(1).contains("Rp184.500")
                    && l.ringkasan.get(2).contains("Rp15.450") && l.ringkasan.get(3).contains("Rp169.050");
            return (ok ? "OK: " : "SALAH: ") + l.baris.size() + " baris; " + l.ringkasan.get(1) + "; " + l.ringkasan.get(2) + "; " + l.ringkasan.get(3);
        });

        kasus("Laporan L2", "Tanggal akhir sebelum tanggal awal", "2026-12-17 s.d. 2026-12-15", "Ditolak dengan pesan validasi", () -> {
            String m = pesan(() -> lap.rekapPeriode(LocalDate.of(2026, 12, 17), LocalDate.of(2026, 12, 15)));
            return m.contains("tidak boleh sebelum") ? "OK: " + m : m;
        });

        System.out.println("RINGKASAN\t" + lulus + "/" + no + " lulus");
    }
}
