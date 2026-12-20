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
import kopma.dao.PelangganDao;
import kopma.model.AnggotaKoperasi;
import kopma.model.Pelanggan;
import kopma.model.Umum;

/** CRUD master Pelanggan (D3). Tidak ada SQL di form; semua lewat PelangganDao. */
public class FormPelanggan extends JFrame {
    private final PelangganDao dao = new PelangganDao();
    private final TabelModel model = new TabelModel("ID", "Nama", "No HP", "Jenis", "Alamat / NIM", "Prodi");
    private final JTable tabel = new JTable(model);
    private List<Pelanggan> data = new ArrayList<>();

    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtHp = new JTextField(18);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"UMUM", "ANGGOTA"});
    private final JTextField txtAlamat = new JTextField(18);
    private final JTextField txtNim = new JTextField(18);
    private final JTextField txtProdi = new JTextField(18);
    private final JTextField txtCari = new JTextField(14);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[] {"SEMUA", "UMUM", "ANGGOTA"});
    private int idTerpilih = 0;

    public FormPelanggan() {
        super("Data Pelanggan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(8, 8, 8, 8));
        tambahBaris(form, 0, "Nama", txtNama);
        tambahBaris(form, 1, "No HP", txtHp);
        tambahBaris(form, 2, "Jenis", cmbJenis);
        tambahBaris(form, 3, "Alamat (umum)", txtAlamat);
        tambahBaris(form, 4, "NIM (anggota)", txtNim);
        tambahBaris(form, 5, "Prodi (anggota)", txtProdi);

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
        cari.add(new JLabel("Cari nama/HP/NIM:")); cari.add(txtCari);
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
        cmbJenis.addActionListener(e -> aturKolom());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        aturKolom();
        setSize(720, 560);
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

    private void aturKolom() {
        boolean anggota = "ANGGOTA".equals(cmbJenis.getSelectedItem());
        txtAlamat.setEnabled(!anggota);
        txtNim.setEnabled(anggota);
        txtProdi.setEnabled(anggota);
    }

    private void muat() throws Exception {
        String f = (String) cmbFilter.getSelectedItem();
        data = dao.cari(txtCari.getText(), "SEMUA".equals(f) ? null : f);    // overloading
        model.setRowCount(0);
        for (Pelanggan p : data) {
            boolean anggota = p.getNim() != null;
            model.addRow(new Object[] {p.getId(), p.getNama(), p.getNoHp(), p.getJenis(),
                anggota ? p.getNim() : p.getAlamat(), p.getProdi()});
        }
    }

    /** Membangun objek dari isian form; setter model menolak data tidak sah. */
    private Pelanggan dariForm() {
        Pelanggan p;
        if ("ANGGOTA".equals(cmbJenis.getSelectedItem())) {
            AnggotaKoperasi a = new AnggotaKoperasi();
            a.setNama(txtNama.getText());
            a.setNoHp(txtHp.getText());
            a.setNim(txtNim.getText());
            a.setProdi(txtProdi.getText().trim());
            p = a;
        } else {
            Umum u = new Umum();
            u.setNama(txtNama.getText());
            u.setNoHp(txtHp.getText());
            u.setAlamat(txtAlamat.getText().trim());
            p = u;
        }
        p.setId(idTerpilih);
        return p;
    }

    private void simpan() throws Exception {
        idTerpilih = 0;
        dao.simpan(dariForm());
        Pesan.info(this, "Data pelanggan tersimpan.");
        bersihkan();
        muat();
    }

    private void ubah() throws Exception {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih dulu baris pelanggan yang akan diubah.");
        }
        dao.ubah(dariForm());
        Pesan.info(this, "Data pelanggan diperbarui.");
        bersihkan();
        muat();
    }

    private void hapus() throws Exception {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih dulu baris pelanggan yang akan dihapus.");
        }
        if (Pesan.konfirmasi(this, "Hapus pelanggan terpilih?")) {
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
        Pelanggan p = data.get(baris);
        idTerpilih = p.getId();
        txtNama.setText(p.getNama());
        txtHp.setText(p.getNoHp());
        cmbJenis.setSelectedItem(p.getJenis());
        txtAlamat.setText(p.getAlamat() == null ? "" : p.getAlamat());
        txtNim.setText(p.getNim() == null ? "" : p.getNim());
        txtProdi.setText(p.getProdi() == null ? "" : p.getProdi());
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtNama.setText(""); txtHp.setText(""); txtAlamat.setText("");
        txtNim.setText(""); txtProdi.setText("");
        cmbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
