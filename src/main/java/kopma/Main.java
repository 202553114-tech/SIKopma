package kopma;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import kopma.model.AnggotaKoperasi;
import kopma.model.DetailPenjualan;
import kopma.model.Pelanggan;
import kopma.model.Penjualan;
import kopma.model.Produk;
import kopma.model.ProdukSatuan;
import kopma.model.ProdukTimbang;
import kopma.model.Umum;
import kopma.util.Format;
import kopma.view.LoginForm;

/**
 * Titik masuk aplikasi.
 *   tanpa argumen : membuka aplikasi GUI (form login)
 *   argumen "demo": menjalankan contoh polymorphism di konsol (tanpa database)
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            demoPolimorfisme();
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // pakai tampilan bawaan Swing
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }

    /** Demo F3/F4: upcasting, dynamic binding, total dihitung tanpa instanceof. */
    private static void demoPolimorfisme() {
        Pelanggan[] daftar = {
            new Umum(1, "Siti Aminah", "081234567801", "Kudus"),
            new AnggotaKoperasi(2, "Budi Santoso", "081234567804", "202553101", "Sistem Informasi")
        };
        Produk beras = new ProdukTimbang("T001", "Beras Premium", 14000, 80);   // upcasting
        Produk buku = new ProdukSatuan("P001", "Buku Tulis", 4500, 100);
        for (Pelanggan pel : daftar) {
            Penjualan nota = new Penjualan(pel, null);
            nota.tambahDetail(new DetailPenjualan(beras, 2.5));
            nota.tambahDetail(new DetailPenjualan(buku, 3));
            System.out.println(pel + " | bruto " + Format.rupiah(nota.getTotalBruto())
                    + " | diskon " + Format.rupiah(nota.getDiskon())
                    + " | bayar " + Format.rupiah(nota.getTotalBayar())
                    + " | batas item " + pel.getBatasItem());
        }
    }
}
