package kopma.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import kopma.model.Produk;
import kopma.model.ProdukSatuan;
import kopma.model.ProdukTimbang;
import kopma.util.AturanBisnisException;
import kopma.util.Koneksi;

public class ProdukDao implements Dao<Produk> {

    static Produk petakan(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        long harga = rs.getLong("harga");
        double stok = rs.getDouble("stok");
        return "TIMBANG".equals(rs.getString("jenis"))
                ? new ProdukTimbang(kode, nama, harga, stok)
                : new ProdukSatuan(kode, nama, harga, stok);
    }

    @Override
    public void simpan(Produk p) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            if (cariKode(p.getKode(), c) != null) {
                throw new AturanBisnisException("Kode produk " + p.getKode() + " sudah dipakai.");
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO produk (kode, nama, jenis, harga, stok) VALUES (?,?,?,?,?)")) {
                ps.setString(1, p.getKode());
                ps.setString(2, p.getNama());
                ps.setString(3, p.getJenis());
                ps.setLong(4, p.getHarga());
                ps.setDouble(5, p.getStok());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void ubah(Produk p) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE produk SET nama=?, jenis=?, harga=?, stok=? WHERE kode=?")) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getJenis());
            ps.setLong(3, p.getHarga());
            ps.setDouble(4, p.getStok());
            ps.setString(5, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Produk p) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produk WHERE kode = ?")) {
            ps.setString(1, p.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new AturanBisnisException("Produk sudah dipakai di nota sehingga tidak dapat dihapus.");
            }
            throw e;
        }
    }

    @Override
    public List<Produk> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading 1: cari berdasarkan kode / nama. */
    public List<Produk> cari(String kata) throws SQLException {
        return cari(kata, null);
    }

    /** Overloading 2: cari + saring jenis (SATUAN / TIMBANG); jenis null = semua. */
    public List<Produk> cari(String kata, String jenis) throws SQLException {
        String sql = "SELECT * FROM produk WHERE (kode LIKE ? OR nama LIKE ?)"
                + (jenis != null ? " AND jenis = ?" : "") + " ORDER BY kode";
        String pola = "%" + (kata == null ? "" : kata.trim()) + "%";
        List<Produk> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (jenis != null) {
                ps.setString(3, jenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    /** Dipakai di dalam transaksi: pakai Connection milik pemanggil. */
    public Produk cariKode(String kode, Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM produk WHERE kode = ?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    /** Mengurangi stok hanya bila cukup; false bila stok kurang. */
    public boolean kurangiStok(String kode, double jumlah, Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE produk SET stok = stok - ? WHERE kode = ? AND stok >= ?")) {
            ps.setDouble(1, jumlah);
            ps.setString(2, kode);
            ps.setDouble(3, jumlah);
            return ps.executeUpdate() == 1;
        }
    }

    public void tambahStok(String kode, double jumlah, Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE produk SET stok = stok + ? WHERE kode = ?")) {
            ps.setDouble(1, jumlah);
            ps.setString(2, kode);
            ps.executeUpdate();
        }
    }
}
