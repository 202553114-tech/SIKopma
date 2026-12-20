package kopma.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Header nota penjualan. Aggregation ke Pelanggan, composition ke DetailPenjualan. */
public class Penjualan {
    private String noNota;
    private LocalDateTime tanggal = LocalDateTime.now();
    private Pelanggan pelanggan;      // aggregation
    private Kasir kasir;              // association
    private String status = "SELESAI";
    private final List<DetailPenjualan> detail = new ArrayList<>();   // composition

    public Penjualan() { }

    public Penjualan(Pelanggan pelanggan, Kasir kasir) {
        setPelanggan(pelanggan);
        this.kasir = kasir;
    }

    public String getNoNota() { return noNota; }
    public void setNoNota(String noNota) { this.noNota = noNota; }
    public LocalDateTime getTanggal() { return tanggal; }
    public void setTanggal(LocalDateTime tanggal) { this.tanggal = tanggal; }
    public Pelanggan getPelanggan() { return pelanggan; }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan harus dipilih");
        }
        this.pelanggan = pelanggan;
    }

    public Kasir getKasir() { return kasir; }
    public void setKasir(Kasir kasir) { this.kasir = kasir; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<DetailPenjualan> getDetail() { return detail; }

    public void tambahDetail(DetailPenjualan d) { detail.add(d); }

    /** Loop atas daftar produk (upcasting) tanpa instanceof / if jenis (F4). */
    public long getTotalBruto() {
        long total = 0;
        for (DetailPenjualan d : detail) {
            total += d.getSubtotal();
        }
        return total;
    }

    public long getDiskon() { return pelanggan.hitungDiskon(getTotalBruto()); }

    public long getTotalBayar() { return getTotalBruto() - getDiskon(); }
}
