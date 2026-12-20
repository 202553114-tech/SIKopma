package kopma.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import kopma.model.AnggotaKoperasi;
import kopma.model.Pelanggan;
import kopma.model.Umum;
import kopma.util.AturanBisnisException;
import kopma.util.Koneksi;

public class PelangganDao implements Dao<Pelanggan> {

    /** Memetakan satu baris tabel pelanggan menjadi objek subclass yang sesuai. */
    static Pelanggan petakan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        if ("ANGGOTA".equals(rs.getString("jenis"))) {
            return new AnggotaKoperasi(id, rs.getString("nama"), rs.getString("no_hp"),
                    rs.getString("nim"), rs.getString("prodi"));
        }
        return new Umum(id, rs.getString("nama"), rs.getString("no_hp"), rs.getString("alamat"));
    }

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_hp, jenis, alamat, nim, prodi) VALUES (?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection()) {
            cekNimGanda(c, p);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                isiParameter(ps, p);
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama=?, no_hp=?, jenis=?, alamat=?, nim=?, prodi=? WHERE id=?";
        try (Connection c = Koneksi.getConnection()) {
            cekNimGanda(c, p);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                isiParameter(ps, p);
                ps.setInt(7, p.getId());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void hapus(Pelanggan p) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id = ?")) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new AturanBisnisException("Pelanggan sudah memiliki transaksi sehingga tidak dapat dihapus.");
            }
            throw e;
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading 1: cari berdasarkan nama / no HP / NIM. */
    public List<Pelanggan> cari(String kata) throws SQLException {
        return cari(kata, null);
    }

    /** Overloading 2: cari + saring jenis (UMUM / ANGGOTA); jenis null = semua. */
    public List<Pelanggan> cari(String kata, String jenis) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM pelanggan WHERE (nama LIKE ? OR no_hp LIKE ? OR nim LIKE ?)");
        if (jenis != null) {
            sql.append(" AND jenis = ?");
        }
        sql.append(" ORDER BY nama");
        String pola = "%" + (kata == null ? "" : kata.trim()) + "%";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            if (jenis != null) {
                ps.setString(4, jenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    private void isiParameter(PreparedStatement ps, Pelanggan p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getNoHp());
        ps.setString(3, p.getJenis());
        ps.setString(4, p.getAlamat());      // null untuk anggota
        ps.setString(5, p.getNim());         // null untuk umum
        ps.setString(6, p.getProdi());
    }

    private void cekNimGanda(Connection c, Pelanggan p) throws SQLException {
        if (p.getNim() == null) {
            return;
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM pelanggan WHERE nim = ? AND id <> ?")) {
            ps.setString(1, p.getNim());
            ps.setInt(2, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new AturanBisnisException("NIM " + p.getNim() + " sudah terdaftar sebagai anggota.");
                }
            }
        }
    }
}
