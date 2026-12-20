package kopma.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import kopma.dao.ProdukDao;
import kopma.model.Produk;
import kopma.model.ProdukSatuan;
import kopma.model.ProdukTimbang;
import kopma.util.Format;
import kopma.util.Validasi;

/** CRUD master Produk (D3). */
public class FormProduk extends JFrame {
    private final ProdukDao dao = new ProdukDao();
    private final TabelModel model = new TabelModel("Kode", "Nama", "Jenis", "Harga", "Stok", "Satuan");
    private final JTable tabel = new JTable(model);
    private List<Produk> data = new ArrayList<>();

    private final JTextField txtKode = new JTextField(14);
    private final JTextField txtNama = new JTextField(18);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"SATUAN", "TIMBANG"});
    private final JTextField txtHarga = new JTextField(14);
    private final JTextField txtStok = new JTextField(14);
    private final JTextField txtCari = new JTextField(14);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[] {"SEMUA", "SATUAN", "TIMBANG"});
    private boolean modeUbah = false;

    public FormProduk() {
        super("Data Produk");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(8, 8, 8, 8));
        tambahBaris(form, 0, "Kode", txtKode);
        tambahBaris(form, 1, "Nama produk", txtNama);
        tambahBaris(form, 2, "Jenis", cmbJenis);
        tambahBaris(form, 3, "Harga (per pcs / kg)", txtHarga);
        tambahBaris(form, 4, "Stok", txtStok);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        tombol.add(btnSimpan); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCari = new JButton("Cari");
        cari.add(new JLabel("Cari kode/nama:")); cari.add(txtCari);
        cari.add(new JLabel("Jenis:")); cari.add(cmbFilter); cari.add(btnCari);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(cari, BorderLayout.NORTH);
        bawah.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);
        add(bawah, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> Pesan.jalankan(this, this::simpan));
        btnUbah.addActionListener(e -> Pesan.jalankan(this, this::ubah));
        btnHapus.addActionListener(e -> Pesan.jalankan(this, this::hapus));
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> Pesan.jalankan(this, this::muat));
        txtCari.addActionListener(e -> Pesan.jalankan(this, this::muat));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        setSize(720, 520);
        setLocationRelativeTo(null);
        Pesan.jalankan(this, this::muat);
    }

    private void tambahBaris(JPanel p, int baris, String label, java.awt.Component c) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 3, 3, 3);
        g.gridy = baris; g.gridx = 0; g.anchor = GridBagConstraints.WEST;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        p.add(c, g);
    }

    private void muat() throws Exception {
        String f = (String) cmbFilter.getSelectedItem();
        data = dao.cari(txtCari.getText(), "SEMUA".equals(f) ? null : f);     // overloading
        model.setRowCount(0);
        for (Produk p : data) {
            model.addRow(new Object[] {p.getKode(), p.getNama(), p.getJenis(),
                Format.rupiah(p.getHarga()), Format.jumlah(p.getStok()), p.getSatuan()});
        }
    }

    private Produk dariForm() {
        Produk p = "TIMBANG".equals(cmbJenis.getSelectedItem()) ? new ProdukTimbang() : new ProdukSatuan();
        p.setKode(txtKode.getText());
        p.setNama(txtNama.getText());
        p.setHarga(Validasi.parseLong(txtHarga.getText(), "Harga"));
        p.setStok(Validasi.parseDouble(txtStok.getText(), "Stok"));
        return p;
    }

    private void simpan() throws Exception {
        dao.simpan(dariForm());
        Pesan.info(this, "Produk tersimpan.");
        bersihkan();
        muat();
    }

    private void ubah() throws Exception {
        if (!modeUbah) {
            throw new IllegalArgumentException("Pilih dulu baris produk yang akan diubah.");
        }
        dao.ubah(dariForm());
        Pesan.info(this, "Produk diperbarui.");
        bersihkan();
        muat();
    }

    private void hapus() throws Exception {
        if (!modeUbah) {
            throw new IllegalArgumentException("Pilih dulu baris produk yang akan dihapus.");
        }
        if (Pesan.konfirmasi(this, "Hapus produk " + txtKode.getText() + "?")) {
            dao.hapus(dariForm());
            bersihkan();
            muat();
        }
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= data.size()) {
            return;
        }
        Produk p = data.get(baris);
        modeUbah = true;
        txtKode.setText(p.getKode());
        txtKode.setEnabled(false);
        txtNama.setText(p.getNama());
        cmbJenis.setSelectedItem(p.getJenis());
        txtHarga.setText(String.valueOf(p.getHarga()));
        txtStok.setText(String.valueOf(p.getStok()));
    }

    private void bersihkan() {
        modeUbah = false;
        txtKode.setEnabled(true);
        txtKode.setText(""); txtNama.setText(""); txtHarga.setText(""); txtStok.setText("");
        cmbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
