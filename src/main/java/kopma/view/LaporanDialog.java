package kopma.view;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.io.File;
import java.text.MessageFormat;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import kopma.service.DataLaporan;
import kopma.util.PdfExporter;

/** Preview laporan, cetak (JTable.print) dan ekspor PDF (L1, L2). */
public class LaporanDialog extends JDialog {
    private final DataLaporan lap;
    private final JTable tabel;

    public LaporanDialog(JFrame induk, DataLaporan lap) {
        super(induk, "Preview - " + lap.judul, true);
        this.lap = lap;

        TabelModel model = new TabelModel(lap.kolom);
        for (Object[] baris : lap.baris) {
            model.addRow(baris);
        }
        tabel = new JTable(model);
        DefaultTableCellRenderer kanan = new DefaultTableCellRenderer();
        kanan.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 0; i < lap.kolom.length; i++) {
            if (lap.kananRata[i]) {
                tabel.getColumnModel().getColumn(i).setCellRenderer(kanan);
            }
        }

        JTextArea atas = new JTextArea(String.join("\n", lap.info));
        atas.setEditable(false);
        atas.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
        JTextArea bawah = new JTextArea(String.join("\n", lap.ringkasan));
        bawah.setEditable(false);
        bawah.setFont(atas.getFont());

        JButton btnPdf = new JButton("Ekspor PDF");
        JButton btnCetak = new JButton("Cetak");
        JButton btnTutup = new JButton("Tutup");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnPdf); tombol.add(btnCetak); tombol.add(btnTutup);

        JPanel selatan = new JPanel(new BorderLayout());
        selatan.add(bawah, BorderLayout.CENTER);
        selatan.add(tombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(selatan, BorderLayout.SOUTH);

        btnPdf.addActionListener(e -> Pesan.jalankan(this, this::eksporPdf));
        btnCetak.addActionListener(e -> Pesan.jalankan(this, this::cetak));
        btnTutup.addActionListener(e -> dispose());
        setSize(800, 480);
        setLocationRelativeTo(induk);
    }

    private void eksporPdf() throws Exception {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(lap.judul.replace(' ', '_') + ".pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".pdf")) {
            f = new File(f.getPath() + ".pdf");
        }
        PdfExporter.ekspor(lap, f);
        Pesan.info(this, "PDF tersimpan di:\n" + f.getAbsolutePath());
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(f);
        }
    }

    private void cetak() throws Exception {
        tabel.print(JTable.PrintMode.FIT_WIDTH,
                new MessageFormat(lap.judul), new MessageFormat("Halaman {0}"));
    }
}
