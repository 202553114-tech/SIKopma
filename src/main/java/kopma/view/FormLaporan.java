package kopma.view;

import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import kopma.service.LaporanService;
import kopma.util.Validasi;

/** Pemilih laporan: L1 bukti per nomor nota, L2 rekap per periode. */
public class FormLaporan extends JFrame {
    private final LaporanService service = new LaporanService();
    private final JTextField txtNota = new JTextField(16);
    private final JTextField txtAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 10);

    public FormLaporan() {
        super("Laporan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel l1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        l1.setBorder(new TitledBorder("L1 - Bukti penjualan per nomor nota"));
        JButton btnL1 = new JButton("Preview");
        l1.add(new JLabel("No nota:")); l1.add(txtNota); l1.add(btnL1);

        JPanel l2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        l2.setBorder(new TitledBorder("L2 - Rekap per periode (yyyy-MM-dd)"));
        JButton btnL2 = new JButton("Preview");
        l2.add(new JLabel("Dari:")); l2.add(txtAwal);
        l2.add(new JLabel("Sampai:")); l2.add(txtAkhir); l2.add(btnL2);

        setLayout(new GridLayout(2, 1, 6, 6));
        add(l1);
        add(l2);

        btnL1.addActionListener(e -> Pesan.jalankan(this, () ->
                new LaporanDialog(this, service.buktiPenjualan(txtNota.getText())).setVisible(true)));
        btnL2.addActionListener(e -> Pesan.jalankan(this, () ->
                new LaporanDialog(this, service.rekapPeriode(
                        Validasi.parseTanggal(txtAwal.getText(), "Tanggal awal"),
                        Validasi.parseTanggal(txtAkhir.getText(), "Tanggal akhir"))).setVisible(true)));
        setSize(560, 190);
        setLocationRelativeTo(null);
    }

    /** Dipakai FormTransaksi untuk langsung membuka bukti nota. */
    public static void tampilkanBukti(JFrame induk, String noNota) {
        Pesan.jalankan(induk, () ->
                new LaporanDialog(induk, new LaporanService().buktiPenjualan(noNota)).setVisible(true));
    }
}
