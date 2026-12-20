package kopma.service;

import java.util.ArrayList;
import java.util.List;

/** Struktur data netral untuk laporan: dipakai preview Swing maupun ekspor PDF. */
public class DataLaporan {
    public final String judul;
    public final List<String> info = new ArrayList<>();        // baris header (No Nota, tanggal, ...)
    public final String[] kolom;
    public final List<Object[]> baris = new ArrayList<>();
    public final List<String> ringkasan = new ArrayList<>();   // baris total di bawah tabel
    public final boolean[] kananRata;                          // kolom bernilai angka

    public DataLaporan(String judul, String[] kolom, boolean[] kananRata) {
        this.judul = judul;
        this.kolom = kolom;
        this.kananRata = kananRata;
    }
}
