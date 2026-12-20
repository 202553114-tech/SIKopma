package kopma.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Pemformat angka rupiah dan jumlah. */
public final class Format {
    private static final DecimalFormatSymbols ID = new DecimalFormatSymbols(Locale.forLanguageTag("id-ID"));
    private Format() { }

    public static String rupiah(long nilai) {
        return "Rp" + new DecimalFormat("#,##0", ID).format(nilai);
    }

    public static String jumlah(double nilai) {
        return new DecimalFormat("#,##0.##", ID).format(nilai);
    }
}
