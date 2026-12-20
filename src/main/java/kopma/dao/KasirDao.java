package kopma.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import kopma.model.Kasir;
import kopma.util.Koneksi;

public class KasirDao {
    /** Mengembalikan Kasir bila username/password cocok, null bila salah. */
    public Kasir login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, nama FROM kasir WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Kasir(rs.getInt("id"), rs.getString("username"), rs.getString("nama")) : null;
            }
        }
    }
}
