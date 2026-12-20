package kopma.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import kopma.dao.LaporanDao;
import kopma.dao.PenjualanDao;
import kopma.model.DetailPenjualan;
import kopma.model.Penjualan;
import kopma.util.AturanBisnisException;
import kopma.util.Format;

public class LaporanService {
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TGL_JAM = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PenjualanDao penjualanDao = new PenjualanDao();
    private final LaporanDao laporanDao = new LaporanDao();

    /** L1: bukti penjualan per nomor nota (header + detail). */
    public DataLaporan buktiPenjualan(String noNota) throws SQLException {
        if (noNota == null || noNota.isBlank()) {
            throw new AturanBisnisException("Nomor nota harus diisi.");
        }
        Penjualan p = penjualanDao.cariNota(noNota.trim());
        if (p == null) {
            throw new AturanBisnisException("Nota " + noNota + " tidak ditemukan.");
        }
        DataLaporan lap = new DataLaporan("BUKTI PENJUALAN KOPERASI MAHASISWA",
                new String[] {"No", "Kode", "Nama Produk", "Jumlah", "Harga", "Subtotal"},
                new boolean[] {true, false, false, true, true, true});
        lap.info.add("No Nota   : " + p.getNoNota() + "  (" + p.getStatus() + ")");
        lap.info.add("Tanggal   : " + p.getTanggal().format(TGL_JAM));
        lap.info.add("Pelanggan : " + p.getPelanggan().getNama() + " [" + p.getPelanggan().getJenis() + "]");
        lap.info.add("Kasir     : " + p.getKasir().getNama());
        int no = 1;
        for (DetailPenjualan d : p.getDetail()) {
            lap.baris.add(new Object[] {no++, d.getProduk().getKode(), d.getProduk().getNama(),
                Format.jumlah(d.getJumlah()) + " " + d.getProduk().getSatuan(),
                Format.rupiah(d.getHargaSatuan()), Format.rupiah(d.getSubtotal())});
        }
        lap.ringkasan.add("Total belanja : " + Format.rupiah(p.getTotalBruto()));
        lap.ringkasan.add("Diskon        : " + Format.rupiah(p.getDiskon()));
        lap.ringkasan.add("Total bayar   : " + Format.rupiah(p.getTotalBayar()));
        return lap;
    }

    /** L2: rekap penjualan per pelanggan untuk rentang tanggal. */
    public DataLaporan rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal == null || akhir == null) {
            throw new AturanBisnisException("Tanggal awal dan akhir harus diisi.");
        }
        if (akhir.isBefore(awal)) {
            throw new AturanBisnisException("Tanggal akhir tidak boleh sebelum tanggal awal.");
        }
        List<Object[]> data = laporanDao.rekapPerPelanggan(awal, akhir);
        DataLaporan lap = new DataLaporan("REKAP PENJUALAN PER PELANGGAN",
                new String[] {"No", "Pelanggan", "Jenis", "Jml Nota", "Jml Item", "Total Belanja", "Total Diskon", "Total Bayar"},
                new boolean[] {true, false, false, true, true, true, true, true});
        lap.info.add("Periode : " + awal.format(TGL) + " s.d. " + akhir.format(TGL));
        long sumBelanja = 0;
        long sumDiskon = 0;
        int sumNota = 0;
        int no = 1;
        for (Object[] r : data) {
            long belanja = (Long) r[4];
            long diskon = (Long) r[5];
            lap.baris.add(new Object[] {no++, r[0], r[1], r[2], r[3],
                Format.rupiah(belanja), Format.rupiah(diskon), Format.rupiah(belanja - diskon)});
            sumBelanja += belanja;
            sumDiskon += diskon;
            sumNota += (Integer) r[2];
        }
        lap.ringkasan.add("Jumlah nota   : " + sumNota);
        lap.ringkasan.add("Total belanja : " + Format.rupiah(sumBelanja));
        lap.ringkasan.add("Total diskon  : " + Format.rupiah(sumDiskon));
        lap.ringkasan.add("Total bayar   : " + Format.rupiah(sumBelanja - sumDiskon));
        return lap;
    }
}
