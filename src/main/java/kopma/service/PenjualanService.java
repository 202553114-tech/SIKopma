package kopma.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import kopma.dao.PenjualanDao;
import kopma.dao.ProdukDao;
import kopma.model.DetailPenjualan;
import kopma.model.Kasir;
import kopma.model.Pelanggan;
import kopma.model.Penjualan;
import kopma.model.Produk;
import kopma.util.AturanBisnisException;
import kopma.util.Koneksi;

/** Aturan bisnis transaksi penjualan + transaksi JDBC (D4). */
public class PenjualanService {
    private final PenjualanDao penjualanDao = new PenjualanDao();
    private final ProdukDao produkDao = new ProdukDao();

    /**
     * Menyimpan nota: cek batas item & stok, simpan header + detail, kurangi stok,
     * semuanya dalam satu transaksi (commit bila sukses, rollback bila gagal).
     */
    public Penjualan simpanNota(Pelanggan pelanggan, Kasir kasir, List<DetailPenjualan> detailInput)
            throws SQLException {
        if (pelanggan == null) {
            throw new AturanBisnisException("Pelanggan belum dipilih.");
        }
        if (detailInput == null || detailInput.isEmpty()) {
            throw new AturanBisnisException("Nota belum berisi produk.");
        }
        if (detailInput.size() > pelanggan.getBatasItem()) {            // dynamic binding
            throw new AturanBisnisException("Jumlah jenis produk (" + detailInput.size()
                    + ") melebihi batas untuk pelanggan " + pelanggan.getJenis()
                    + " (maksimal " + pelanggan.getBatasItem() + ").");
        }
        Set<String> sudahAda = new HashSet<>();
        for (DetailPenjualan d : detailInput) {
            if (!sudahAda.add(d.getProduk().getKode())) {
                throw new AturanBisnisException("Produk " + d.getProduk().getKode() + " muncul lebih dari sekali di nota.");
            }
        }

        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                Penjualan nota = new Penjualan(pelanggan, kasir);
                nota.setTanggal(LocalDateTime.now());
                for (DetailPenjualan d : detailInput) {
                    Produk terbaru = produkDao.cariKode(d.getProduk().getKode(), c);   // harga & data terkini
                    if (terbaru == null) {
                        throw new AturanBisnisException("Produk " + d.getProduk().getKode() + " tidak ditemukan.");
                    }
                    nota.tambahDetail(new DetailPenjualan(terbaru, d.getJumlah()));
                    if (!produkDao.kurangiStok(terbaru.getKode(), d.getJumlah(), c)) {
                        throw new AturanBisnisException("Stok " + terbaru.getNama() + " tidak cukup (tersedia "
                                + terbaru.getStok() + " " + terbaru.getSatuan() + ").");
                    }
                }
                penjualanDao.simpan(nota, c);
                c.commit();
                return nota;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Membatalkan nota: status jadi BATAL dan stok dikembalikan, atomik. */
    public void batalkanNota(String noNota) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                Penjualan nota = penjualanDao.cariNota(noNota, c);
                if (nota == null) {
                    throw new AturanBisnisException("Nota " + noNota + " tidak ditemukan.");
                }
                if ("BATAL".equals(nota.getStatus())) {
                    throw new AturanBisnisException("Nota " + noNota + " sudah dibatalkan.");
                }
                for (DetailPenjualan d : nota.getDetail()) {
                    produkDao.tambahStok(d.getProduk().getKode(), d.getJumlah(), c);
                }
                penjualanDao.ubahStatus(noNota, "BATAL", c);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
