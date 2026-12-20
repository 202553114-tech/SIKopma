package kopma;

import kopma.util.Koneksi;

/** Dijalankan dengan -Ddb.config=... yang menunjuk port salah, untuk menguji pesan koneksi gagal. */
public class UjiKoneksiGagal {
    public static void main(String[] args) {
        try {
            Koneksi.getConnection().close();
            System.out.println("TIDAK ADA PENOLAKAN");
        } catch (Exception e) {
            System.out.println(e.getMessage().split("\\(")[0].trim());
        }
    }
}
