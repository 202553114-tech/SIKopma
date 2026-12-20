package kopma.model;

/** Pelanggan umum: tanpa diskon, maksimal 5 jenis produk per nota. */
public class Umum extends Pelanggan {
    private String alamat;

    public Umum() { super(); }

    public Umum(int id, String nama, String noHp, String alamat) {
        super(id, nama, noHp);       // super(...)
        this.alamat = alamat;
    }

    @Override public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    @Override public String getJenis() { return "UMUM"; }
    @Override public int getBatasItem() { return 5; }
    @Override public long hitungDiskon(long totalBruto) { return 0; }
}
