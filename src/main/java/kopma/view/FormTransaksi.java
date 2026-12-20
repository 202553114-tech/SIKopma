package kopma.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import kopma.dao.PelangganDao;
import kopma.dao.PenjualanDao;
import kopma.dao.ProdukDao;
import kopma.model.DetailPenjualan;
import kopma.model.Kasir;
import kopma.model.Pelanggan;
import kopma.model.Penjualan;
import kopma.model.Produk;
import kopma.service.PenjualanService;
import kopma.util.Format;
import kopma.util.Validasi;

/** Transaksi master-detail (D4): nota baru, daftar nota, pembatalan. */
public class FormTransaksi extends JFrame {
    private final Kasir kasir;
    private final PelangganDao pelangganDao = new PelangganDao();
    private final ProdukDao produkDao = new ProdukDao();
    private final PenjualanDao penjualanDao = new PenjualanDao();
    private final PenjualanService service = new PenjualanService();

    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<Produk> cmbProduk = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField(6);
    private final JLabel lblInfo = new JLabel(" ");
    private final TabelModel modelKeranjang = new TabelModel("Kode", "Nama", "Jumlah", "Harga", "Subtotal");
    private final JTable tabelKeranjang = new JTable(modelKeranjang);
    private final JLabel lblTotal = new JLabel("Total: Rp0");
    private final JLabel lblDiskon = new JLabel("Diskon: Rp0");
    private final JLabel lblBayar = new JLabel("Bayar: Rp0");
    private final List<DetailPenjualan> keranjang = new ArrayList<>();

    private final TabelModel modelNota = new TabelModel("No Nota", "Tanggal", "Pelanggan", "Kasir", "Status");
    private final JTable tabelNota = new JTable(modelNota);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[] {"SEMUA", "SELESAI", "BATAL"});
    private List<Penjualan> daftarNota = new ArrayList<>();

    public FormTransaksi(Kasir kasir) {
        super("Transaksi Penjualan");
        this.kasir = kasir;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Nota Baru", panelNotaBaru());
        tab.addTab("Daftar Nota", panelDaftarNota());
        add(tab);
        setSize(820, 560);
        setLocationRelativeTo(null);
        Pesan.jalankan(this, this::muatMaster);
        Pesan.jalankan(this, this::muatNota);
    }

    private JPanel panelNotaBaru() {
        JPanel atas = new JPanel(new GridLayout(0, 1));
        JPanel b1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b1.add(new JLabel("Kasir: " + kasir.getNama() + "   Pelanggan:"));
        b1.add(cmbPelanggan);
        JPanel b2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        b2.add(new JLabel("Produk:")); b2.add(cmbProduk);
        b2.add(new JLabel("Jumlah (pcs / kg):")); b2.add(txtJumlah); b2.add(btnTambah);
        atas.add(b1); atas.add(b2); atas.add(lblInfo);

        JPanel total = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 4));
        JButton btnHapusBaris = new JButton("Hapus Baris");
        JButton btnReset = new JButton("Reset");
        JButton btnSimpan = new JButton("Simpan Nota");
        total.add(btnHapusBaris); total.add(btnReset);
        total.add(lblTotal); total.add(lblDiskon); total.add(lblBayar); total.add(btnSimpan);

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(6, 6, 6, 6));
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        p.add(total, BorderLayout.SOUTH);

        cmbPelanggan.addActionListener(e -> {
            tampilkanInfo();
            hitungTotal();
        });
        btnTambah.addActionListener(e -> Pesan.jalankan(this, this::tambahBaris));
        btnHapusBaris.addActionListener(e -> hapusBaris());
        btnReset.addActionListener(e -> resetKeranjang());
        btnSimpan.addActionListener(e -> Pesan.jalankan(this, this::simpanNota));
        return p;
    }

    private JPanel panelDaftarNota() {
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnMuat = new JButton("Muat Ulang");
        JButton btnBatal = new JButton("Batalkan Nota");
        JButton btnBukti = new JButton("Cetak Bukti (L1)");
        atas.add(new JLabel("Status:")); atas.add(cmbStatus);
        atas.add(btnMuat); atas.add(btnBatal); atas.add(btnBukti);

        JPanel p = new JPanel(new BorderLayout());
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelNota), BorderLayout.CENTER);

        btnMuat.addActionListener(e -> Pesan.jalankan(this, this::muatNota));
        cmbStatus.addActionListener(e -> Pesan.jalankan(this, this::muatNota));
        btnBatal.addActionListener(e -> Pesan.jalankan(this, this::batalkanNota));
        btnBukti.addActionListener(e -> Pesan.jalankan(this, () -> FormLaporan.tampilkanBukti(this, notaTerpilih().getNoNota())));
        return p;
    }

    private void muatMaster() throws SQLException {
        cmbPelanggan.removeAllItems();
        for (Pelanggan p : pelangganDao.cariSemua()) {
            cmbPelanggan.addItem(p);
        }
        cmbProduk.removeAllItems();
        for (Produk p : produkDao.cariSemua()) {
            cmbProduk.addItem(p);
        }
        tampilkanInfo();
    }

    private void muatNota() throws SQLException {
        String s = (String) cmbStatus.getSelectedItem();
        daftarNota = penjualanDao.cariSemua("SEMUA".equals(s) ? null : s);
        modelNota.setRowCount(0);
        for (Penjualan n : daftarNota) {
            modelNota.addRow(new Object[] {n.getNoNota(), n.getTanggal().toString().replace('T', ' '),
                n.getPelanggan().getNama(), n.getKasir().getNama(), n.getStatus()});
        }
    }

    private Penjualan notaTerpilih() {
        int i = tabelNota.getSelectedRow();
        if (i < 0) {
            throw new IllegalArgumentException("Pilih dulu satu nota pada tabel.");
        }
        return daftarNota.get(i);
    }

    private void tampilkanInfo() {
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (p == null) {
            lblInfo.setText(" ");
            return;
        }
        lblInfo.setText("  Batas " + p.getBatasItem() + " jenis produk per nota; diskon contoh untuk Rp100.000: "
                + Format.rupiah(p.hitungDiskon(100_000)));
    }

    private void tambahBaris() {
        Produk produk = (Produk) cmbProduk.getSelectedItem();
        if (produk == null) {
            throw new IllegalArgumentException("Produk belum dipilih.");
        }
        double jumlah = Validasi.parseDouble(txtJumlah.getText(), "Jumlah");
        for (DetailPenjualan d : keranjang) {
            if (d.getProduk().getKode().equals(produk.getKode())) {
                throw new IllegalArgumentException("Produk sudah ada di nota. Hapus barisnya dulu bila ingin mengubah jumlah.");
            }
        }
        DetailPenjualan d = new DetailPenjualan(produk, jumlah);     // validasi jumlah dilakukan model
        keranjang.add(d);
        modelKeranjang.addRow(new Object[] {produk.getKode(), produk.getNama(),
            Format.jumlah(jumlah) + " " + produk.getSatuan(), Format.rupiah(produk.getHarga()),
            Format.rupiah(d.getSubtotal())});
        txtJumlah.setText("");
        hitungTotal();
    }

    private void hapusBaris() {
        int i = tabelKeranjang.getSelectedRow();
        if (i >= 0) {
            keranjang.remove(i);
            modelKeranjang.removeRow(i);
            hitungTotal();
        }
    }

    private void resetKeranjang() {
        keranjang.clear();
        modelKeranjang.setRowCount(0);
        hitungTotal();
    }

    private void hitungTotal() {
        Pelanggan pel = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (pel == null) {
            return;
        }
        Penjualan sementara = new Penjualan(pel, kasir);
        for (DetailPenjualan d : keranjang) {
            sementara.tambahDetail(d);
        }
        lblTotal.setText("Total: " + Format.rupiah(sementara.getTotalBruto()));
        lblDiskon.setText("Diskon: " + Format.rupiah(sementara.getDiskon()));
        lblBayar.setText("Bayar: " + Format.rupiah(sementara.getTotalBayar()));
    }

    private void simpanNota() throws Exception {
        Penjualan nota = service.simpanNota((Pelanggan) cmbPelanggan.getSelectedItem(), kasir, keranjang);
        resetKeranjang();
        muatMaster();
        muatNota();
        if (Pesan.konfirmasi(this, "Nota " + nota.getNoNota() + " tersimpan (bayar "
                + Format.rupiah(nota.getTotalBayar()) + ").\nTampilkan bukti penjualan?")) {
            FormLaporan.tampilkanBukti(this, nota.getNoNota());
        }
    }

    private void batalkanNota() throws Exception {
        Penjualan n = notaTerpilih();
        if (Pesan.konfirmasi(this, "Batalkan nota " + n.getNoNota() + "? Stok akan dikembalikan.")) {
            service.batalkanNota(n.getNoNota());
            muatMaster();
            muatNota();
            Pesan.info(this, "Nota dibatalkan dan stok dikembalikan.");
        }
    }
}
