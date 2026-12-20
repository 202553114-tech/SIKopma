package kopma.util;

/** Pelanggaran aturan bisnis/validasi yang pesannya aman ditampilkan ke pengguna. */
public class AturanBisnisException extends RuntimeException {
    public AturanBisnisException(String pesan) { super(pesan); }
}
