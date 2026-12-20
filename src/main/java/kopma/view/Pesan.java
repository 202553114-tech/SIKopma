package kopma.view;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import kopma.util.AturanBisnisException;

/** Dialog pesan + penanganan exception ramah pengguna (Q1). */
public final class Pesan {
    private Pesan() { }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Menjalankan aksi tombol dan menerjemahkan exception menjadi pesan yang mudah dipahami. */
    public static void jalankan(Component parent, Aksi aksi) {
        try {
            aksi.jalankan();
        } catch (IllegalArgumentException | AturanBisnisException e) {
            peringatan(parent, e.getMessage());
        } catch (SQLException e) {
            error(parent, "Terjadi kesalahan database:\n" + e.getMessage());
        } catch (Exception e) {
            error(parent, "Terjadi kesalahan tak terduga: " + e);
        }
    }
}
