package kopma.model;

import kopma.util.Validasi;

/** Superclass abstract aktor pembeli (F3). Semua atribut private (F2). */
public abstract class Pelanggan {
    private int id;
    private String nama;
    private String noHp;

    /** Constructor kosong (F1). */
    protected Pelanggan() { }

    /** Constructor berparameter (F1). */
    protected Pelanggan(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = Validasi.wajibIsi(nama, "Nama"); }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = Validasi.noHpValid(noHp); }

    /** Atribut khusus subclass; default null agar DAO tidak perlu instanceof. */
    public String getAlamat() { return null; }
    public String getNim() { return null; }
    public String getProdi() { return null; }

    /** Nilai kolom pelanggan.jenis. */
    public abstract String getJenis();

    /** Batas jumlah jenis produk dalam satu nota (aturan bisnis, di-override). */
    public abstract int getBatasItem();

    /** Diskon rupiah untuk total belanja tertentu (aturan bisnis, di-override). */
    public abstract long hitungDiskon(long totalBruto);

    @Override
    public String toString() { return nama + " (" + getJenis() + ")"; }
}
