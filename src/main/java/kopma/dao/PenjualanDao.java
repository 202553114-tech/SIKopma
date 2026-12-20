package kopma.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import kopma.model.DetailPenjualan;
import kopma.model.Kasir;
import kopma.model.Penjualan;
import kopma.model.Produk;
import kopma.model.ProdukSatuan;
import kopma.model.ProdukTimbang;
import kopma.util.Koneksi;

public class PenjualanDao implements Dao<Penjualan> {

    private static final String SELECT_HEADER =
            "SELECT p.no_nota, p.tanggal, p.status, g.*, k.id AS k_id, k.username, k.nama AS k_nama "
          + "FROM penjualan p JOIN pelanggan g ON g.id = p.id_pelanggan "
          + "JOIN kasir k ON k.id = p.id_kasir ";

    /** Simpan header + detail dalam satu transaksi milik DAO sendiri (tanpa stok). */
    @Override
    public void simpan(Penjualan p) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                simpan(p, c);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Simpan header + detail memakai Connection milik pemanggil (dipakai PenjualanService). */
    public void simpan(Penjualan p, Connection c) throws SQLException {
        if (p.getNoNota() == null) {
            p.setNoNota(buatNoNota(c, p.getTanggal().toLocalDate()));
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO penjualan (no_nota, tanggal, id_pelanggan, id_kasir, total_bruto, diskon, total_bayar, status) "
              + "VALUES (?,?,?,?,?,?,?,?)")) {
            ps.setString(1, p.getNoNota());
            ps.setTimestamp(2, Timestamp.valueOf(p.getTanggal()));
            ps.setInt(3, p.getPelanggan().getId());
            ps.setInt(4, p.getKasir().getId());
            ps.setLong(5, p.getTotalBruto());
            ps.setLong(6, p.getDiskon());
            ps.setLong(7, p.getTotalBayar());
            ps.setString(8, p.getStatus());
            ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO detail_penjualan (no_nota, kode_produk, jumlah, harga_satuan, subtotal) VALUES (?,?,?,?,?)")) {
            for (DetailPenjualan d : p.getDetail()) {
                ps.setString(1, p.getNoNota());
                ps.setString(2, d.getProduk().getKode());
                ps.setDouble(3, d.getJumlah());
                ps.setLong(4, d.getHargaSatuan());
                ps.setLong(5, d.getSubtotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public void ubah(Penjualan p) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            ubahStatus(p.getNoNota(), p.getStatus(), c);
        }
    }

    public void ubahStatus(String noNota, String status, Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE penjualan SET status = ? WHERE no_nota = ?")) {
            ps.setString(1, status);
            ps.setString(2, noNota);
            ps.executeUpdate();
        }
    }

    /** Nota tidak dihapus; gunakan pembatalan di PenjualanService agar stok kembali. */
    @Override
    public void hapus(Penjualan p) {
        throw new UnsupportedOperationException("Nota tidak dihapus, gunakan pembatalan nota.");
    }

    @Override
    public List<Penjualan> cariSemua() throws SQLException {
        return cariSemua(null);
    }

    /** Daftar header nota (tanpa detail), terbaru lebih dulu; status null = semua. */
    public List<Penjualan> cariSemua(String status) throws SQLException {
        String sql = SELECT_HEADER + (status != null ? "WHERE p.status = ? " : "") + "ORDER BY p.tanggal DESC, p.no_nota DESC";
        List<Penjualan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (status != null) {
                ps.setString(1, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakanHeader(rs));
                }
            }
        }
        return hasil;
    }

    /** Nota lengkap (header + detail) berdasarkan nomor; null bila tidak ada. */
    public Penjualan cariNota(String noNota) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return cariNota(noNota, c);
        }
    }

    public Penjualan cariNota(String noNota, Connection c) throws SQLException {
        Penjualan p = null;
        try (PreparedStatement ps = c.prepareStatement(SELECT_HEADER + "WHERE p.no_nota = ?")) {
            ps.setString(1, noNota);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    p = petakanHeader(rs);
                }
            }
        }
        if (p == null) {
            return null;
        }
        String sql = "SELECT d.jumlah, d.harga_satuan, pr.kode, pr.nama, pr.jenis "
                   + "FROM detail_penjualan d JOIN produk pr ON pr.kode = d.kode_produk "
                   + "WHERE d.no_nota = ? ORDER BY d.id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noNota);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long harga = rs.getLong("harga_satuan");   // harga saat transaksi
                    Produk pr = "TIMBANG".equals(rs.getString("jenis"))
                            ? new ProdukTimbang(rs.getString("kode"), rs.getString("nama"), harga, 0)
                            : new ProdukSatuan(rs.getString("kode"), rs.getString("nama"), harga, 0);
                    p.tambahDetail(new DetailPenjualan(pr, rs.getDouble("jumlah")));
                }
            }
        }
        return p;
    }

    private Penjualan petakanHeader(ResultSet rs) throws SQLException {
        Penjualan p = new Penjualan();
        p.setNoNota(rs.getString("no_nota"));
        p.setTanggal(rs.getTimestamp("tanggal").toLocalDateTime());
        p.setStatus(rs.getString("status"));
        p.setPelanggan(PelangganDao.petakan(rs));
        p.setKasir(new Kasir(rs.getInt("k_id"), rs.getString("username"), rs.getString("k_nama")));
        return p;
    }

    /** Format NJyyyyMMdd-0001, nomor urut per hari. Dipanggil di dalam transaksi. */
    private String buatNoNota(Connection c, LocalDate tgl) throws SQLException {
        String awalan = "NJ" + tgl.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(no_nota, -4) AS UNSIGNED)), 0) + 1 FROM penjualan WHERE no_nota LIKE ?")) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return awalan + String.format("%04d", rs.getInt(1));
            }
        }
    }
}
