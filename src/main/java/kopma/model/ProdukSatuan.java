package kopma.model;

/** Produk dijual per pcs: subtotal = harga x jumlah bulat. */
public class ProdukSatuan extends Produk {
    public ProdukSatuan() { super(); }

    public ProdukSatuan(String kode, String nama, long harga, double stok) {
        super(kode, nama, harga, stok);
    }

    @Override public String getJenis() { return "SATUAN"; }
    @Override public String getSatuan() { return "pcs"; }

    @Override
    public void validasiJumlah(double jumlah) {
        if (jumlah < 1 || jumlah != Math.floor(jumlah)) {
            throw new IllegalArgumentException("Jumlah produk satuan harus bilangan bulat minimal 1");
        }
    }

    @Override
    public long hitungSubtotal(double jumlah) {
        return getHarga() * Math.round(jumlah);
    }
}
