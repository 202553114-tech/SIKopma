package kopma.util;

/** Helper validasi dasar yang dipakai setter model (F2). */
public final class Validasi {
    private Validasi() { }

    public static String wajibIsi(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong");
        }
        return nilai.trim();
    }

    public static long hargaValid(long harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0");
        }
        return harga;
    }

    public static double stokValid(double stok) {
        if (stok < 0 || Double.isNaN(stok)) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        return stok;
    }

    public static String noHpValid(String noHp) {
        String h = wajibIsi(noHp, "No HP");
        if (!h.matches("[0-9+]{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa angka 8-15 digit");
        }
        return h;
    }

    /** Parse angka bulat dari teks input; melempar IllegalArgumentException yang ramah. */
    public static long parseLong(String teks, String namaField) {
        try {
            return Long.parseLong(wajibIsi(teks, namaField));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka bulat");
        }
    }

    public static double parseDouble(String teks, String namaField) {
        try {
            return Double.parseDouble(wajibIsi(teks, namaField).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka");
        }
    }

    public static java.time.LocalDate parseTanggal(String teks, String namaField) {
        try {
            return java.time.LocalDate.parse(wajibIsi(teks, namaField));
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException(namaField + " harus berformat yyyy-MM-dd, contoh 2026-12-15");
        }
    }
}
