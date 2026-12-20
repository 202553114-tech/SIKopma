package kopma.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import kopma.util.Koneksi;

/** Query laporan L2 (JOIN 3 tabel + agregasi). */
public class LaporanDao {

    /**
     * Rekap per pelanggan pada periode tertentu (nota berstatus SELESAI).
     * Kolom: nama, jenis, jumlah nota, jumlah baris item, total belanja, total diskon.
     * Total diskon diambil lewat subquery agar tidak terhitung ganda akibat JOIN ke detail.
     */
    public List<Object[]> rekapPerPelanggan(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql =
            "SELECT g.nama, g.jenis, COUNT(DISTINCT p.no_nota) AS jml_nota, COUNT(d.id) AS jml_item, "
          + "       SUM(d.subtotal) AS total_belanja, "
          + "       (SELECT COALESCE(SUM(p2.diskon), 0) FROM penjualan p2 "
          + "         WHERE p2.id_pelanggan = g.id AND p2.status = 'SELESAI' "
          + "           AND DATE(p2.tanggal) BETWEEN ? AND ?) AS total_diskon "
          + "FROM penjualan p "
          + "JOIN pelanggan g ON g.id = p.id_pelanggan "
          + "JOIN detail_penjualan d ON d.no_nota = p.no_nota "
          + "WHERE p.status = 'SELESAI' AND DATE(p.tanggal) BETWEEN ? AND ? "
          + "GROUP BY g.id, g.nama, g.jenis "
          + "ORDER BY total_belanja DESC, g.nama";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            ps.setDate(3, Date.valueOf(awal));
            ps.setDate(4, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Object[] {
                        rs.getString("nama"), rs.getString("jenis"),
                        rs.getInt("jml_nota"), rs.getInt("jml_item"),
                        rs.getLong("total_belanja"), rs.getLong("total_diskon")
                    });
                }
            }
        }
        return hasil;
    }
}
