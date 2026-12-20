package kopma.view;

import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import kopma.model.Kasir;

public class MenuUtama extends JFrame {
    private final Kasir kasir;

    public MenuUtama(Kasir kasir) {
        super("SIKopma - Menu Utama");
        this.kasir = kasir;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridLayout(0, 1, 8, 8));
        p.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel sapa = new JLabel("Kasir: " + kasir.getNama(), SwingConstants.CENTER);
        sapa.setFont(sapa.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        p.add(sapa);
        p.add(tombol("Data Pelanggan", () -> new FormPelanggan().setVisible(true)));
        p.add(tombol("Data Produk", () -> new FormProduk().setVisible(true)));
        p.add(tombol("Transaksi Penjualan", () -> new FormTransaksi(kasir).setVisible(true)));
        p.add(tombol("Laporan (Bukti Nota & Rekap)", () -> new FormLaporan().setVisible(true)));
        p.add(tombol("Logout", () -> {
            new LoginForm().setVisible(true);
            dispose();
        }));
        setContentPane(p);
        pack();
        setSize(Math.max(getWidth(), 340), getHeight());
        setLocationRelativeTo(null);
    }

    private JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }

    public Kasir getKasir() { return kasir; }
}
