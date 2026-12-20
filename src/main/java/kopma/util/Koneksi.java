package kopma.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class pembuat koneksi JDBC; konfigurasi dibaca dari db.properties (D2). */
public final class Koneksi {
    private static Properties prop;

    private Koneksi() { }

    private static synchronized Properties muat() throws SQLException {
        if (prop != null) {
            return prop;
        }
        Properties p = new Properties();
        String luar = System.getProperty("db.config");     // opsional: -Ddb.config=/path/db.properties
        try (InputStream in = luar != null
                ? new FileInputStream(luar)
                : Koneksi.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new SQLException("File db.properties tidak ditemukan.");
            }
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("Gagal membaca db.properties: " + e.getMessage(), e);
        }
        prop = p;
        return prop;
    }

    /** Koneksi baru; pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = muat();
        try {
            return DriverManager.getConnection(
                    p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke MySQL. Pastikan server MySQL aktif, "
                    + "database db_kopma sudah dibuat, dan db.properties benar. (" + e.getMessage() + ")", e);
        }
    }
}
