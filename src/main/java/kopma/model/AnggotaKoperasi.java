package kopma.model;

import kopma.util.Validasi;

/** Anggota koperasi: diskon 10% (maks Rp25.000), maksimal 10 jenis produk per nota. */
public class AnggotaKoperasi extends Pelanggan {
    public static final int PERSEN_DISKON = 10;
    public static final long DISKON_MAKS = 25_000;

    private String nim;
    private String prodi;

    public AnggotaKoperasi() { super(); }

    public AnggotaKoperasi(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);       // super(...)
        setNim(nim);
        this.prodi = prodi;
    }

    @Override public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = Validasi.wajibIsi(nim, "NIM"); }

    @Override public String getProdi() { return prodi; }
    public void setProdi(String prodi) { this.prodi = prodi; }

    @Override public String getJenis() { return "ANGGOTA"; }
    @Override public int getBatasItem() { return 10; }

    @Override
    public long hitungDiskon(long totalBruto) {
        return Math.min(totalBruto * PERSEN_DISKON / 100, DISKON_MAKS);
    }
}
