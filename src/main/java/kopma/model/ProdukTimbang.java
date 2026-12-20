package kopma.model;

/** Produk dijual per kg: harga x berat, dibulatkan ke Rp100 terdekat; minimal 0,1 kg. */
public class ProdukTimbang extends Produk {
    public static final double BERAT_MIN = 0.1;

    public ProdukTimbang() { super(); }

    public ProdukTimbang(String kode, String nama, long harga, double stok) {
        super(kode, nama, harga, stok);
    }

    @Override public String getJenis() { return "TIMBANG"; }
    @Override public String getSatuan() { return "kg"; }

    @Override
    public void validasiJumlah(double jumlah) {
        if (jumlah < BERAT_MIN) {
            throw new IllegalArgumentException("Berat minimal " + BERAT_MIN + " kg");
        }
    }

    @Override
    public long hitungSubtotal(double jumlah) {
        return Math.round(getHarga() * jumlah / 100.0) * 100;
    }
}
