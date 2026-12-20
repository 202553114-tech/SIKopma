package kopma.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import kopma.service.DataLaporan;

/** Ekspor DataLaporan ke PDF memakai OpenPDF (L1, L2). */
public final class PdfExporter {
    private PdfExporter() { }

    public static void ekspor(DataLaporan lap, File tujuan) throws IOException {
        Document doc = new Document(lap.kolom.length > 6 ? PageSize.A4.rotate() : PageSize.A4, 40, 40, 40, 40);
        try (FileOutputStream out = new FileOutputStream(tujuan)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            Font fJudul = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font fTebal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font fBiasa = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font fMono = FontFactory.getFont(FontFactory.COURIER, 10);

            Paragraph judul = new Paragraph(lap.judul, fJudul);
            judul.setAlignment(Element.ALIGN_CENTER);
            judul.setSpacingAfter(10);
            doc.add(judul);
            for (String baris : lap.info) {
                doc.add(new Paragraph(baris, fMono));
            }
            doc.add(new Paragraph(" ", fBiasa));

            PdfPTable tabel = new PdfPTable(lap.kolom.length);
            tabel.setWidthPercentage(100);
            for (String k : lap.kolom) {
                PdfPCell sel = new PdfPCell(new Phrase(k, fTebal));
                sel.setBackgroundColor(new java.awt.Color(220, 220, 220));
                sel.setHorizontalAlignment(Element.ALIGN_CENTER);
                sel.setPadding(4);
                tabel.addCell(sel);
            }
            for (Object[] baris : lap.baris) {
                for (int i = 0; i < baris.length; i++) {
                    PdfPCell sel = new PdfPCell(new Phrase(String.valueOf(baris[i]), fBiasa));
                    sel.setHorizontalAlignment(lap.kananRata[i] ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
                    sel.setPadding(4);
                    tabel.addCell(sel);
                }
            }
            doc.add(tabel);

            doc.add(new Paragraph(" ", fBiasa));
            for (String baris : lap.ringkasan) {
                doc.add(new Paragraph(baris, fMono));
            }
            doc.close();      // harus sebelum stream ditutup
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
    }
}
