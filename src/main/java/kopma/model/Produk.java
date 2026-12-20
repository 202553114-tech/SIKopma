package kopma.model;

import kopma.util.Validasi;

/** Superclass abstract objek yang dijual (F3, F4). */
public abstract class Produk {
    private String kode;
    private String nama;
    private long harga;      // harga per satuan (pcs atau kg)
    private double stok;

    protected Produk() { }

    protected Produk(String kode, String nama, long harga, double stok) {
        setKode(kode);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = Validasi.wajibIsi(kode, "Kode").toUpperCase(); }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = Validasi.wajibIsi(nama, "Nama produk"); }

    public long getHarga() { return harga; }
    public void setHarga(long harga) { this.harga = Validasi.hargaValid(harga); }

    public double getStok() { return stok; }
    public void setStok(double stok) { this.stok = Validasi.stokValid(stok); }

    public abstract String getJenis();

    /** Nama satuan untuk tampilan: pcs atau kg. */
    public abstract String getSatuan();

    /** Memeriksa jumlah beli sah untuk jenis produk ini; melempar IllegalArgumentException. */
    public abstract void validasiJumlah(double jumlah);

    /** Subtotal rupiah untuk jumlah tertentu (aturan harga, di-override). */
    public abstract long hitungSubtotal(double jumlah);

    @Override
    public String toString() { return kode + " - " + nama; }
}
