package kopma.model;

/** Baris nota. Composition: hidup di dalam Penjualan. */
public class DetailPenjualan {
    private Produk produk;
    private double jumlah;
    private long hargaSatuan;   // harga saat transaksi (snapshot)
    private long subtotal;

    public DetailPenjualan() { }

    public DetailPenjualan(Produk produk, double jumlah) {
        setProduk(produk);
        setJumlah(jumlah);
    }

    public Produk getProduk() { return produk; }

    public void setProduk(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk harus dipilih");
        }
        this.produk = produk;
        this.hargaSatuan = produk.getHarga();
    }

    public double getJumlah() { return jumlah; }

    public void setJumlah(double jumlah) {
        if (produk != null) {
            produk.validasiJumlah(jumlah);        // dynamic binding
        } else if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.jumlah = jumlah;
    }

    public long getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(long hargaSatuan) { this.hargaSatuan = hargaSatuan; }

    /** Subtotal dihitung polimorfis oleh subclass Produk. */
    public long getSubtotal() {
        return produk != null ? produk.hitungSubtotal(jumlah) : subtotal;
    }

    public void setSubtotal(long subtotal) { this.subtotal = subtotal; }
}
