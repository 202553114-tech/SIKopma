package kopma;

import java.io.File;
import java.time.LocalDate;
import kopma.service.LaporanService;
import kopma.util.PdfExporter;

/** Membuat PDF L1 dan L2 dari data contoh: java kopma.CetakLaporanContoh <folder-tujuan>. */
public class CetakLaporanContoh {
    public static void main(String[] args) throws Exception {
        File dir = new File(args.length > 0 ? args[0] : ".");
        dir.mkdirs();
        LaporanService s = new LaporanService();
        PdfExporter.ekspor(s.buktiPenjualan("NJ20261217-0001"), new File(dir, "L1_Bukti_Penjualan_NJ20261217-0001.pdf"));
        PdfExporter.ekspor(s.rekapPeriode(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 17)),
                new File(dir, "L2_Rekap_Penjualan_2026-12-15_sd_2026-12-17.pdf"));
        System.out.println("PDF dibuat di " + dir.getAbsolutePath());
    }
}
