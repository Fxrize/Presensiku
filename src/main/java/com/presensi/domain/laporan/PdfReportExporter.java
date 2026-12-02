package com.presensi.domain.laporan;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.presensi.domain.enums.FormatLaporan;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@Component
public class PdfReportExporter implements ReportExporter {

    @Override
    public FormatLaporan getFormat() {
        return FormatLaporan.PDF;
    }

    @Override
    public String getContentType() {
        return "application/pdf";
    }

    @Override
    public String getFileExtension() {
        return "pdf";
    }

    @Override
    public byte[] export(String judulPeriode, List<BarisRekapKaryawan> data) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 28, 28, 32, 28);
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 15, Font.BOLD, new Color(30, 27, 75));
            Font subFont = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(82, 82, 107));
            Font headFont = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
            Font bodyFont = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(30, 27, 75));

            Paragraph title = new Paragraph("Laporan Rekap Presensi Karyawan", titleFont);
            title.setSpacingAfter(4);
            document.add(title);

            Paragraph period = new Paragraph("Periode: " + judulPeriode + " | Sistem PresensiKaryawan", subFont);
            period.setSpacingAfter(14);
            document.add(period);

            PdfPTable table = new PdfPTable(new float[]{1.2f, 2.0f, 1.5f, 1.4f, 0.8f, 0.9f, 0.9f, 1.0f, 1.5f, 1.4f, 1.5f});
            table.setWidthPercentage(100);

            String[] headers = {
                "NIP", "Nama", "Status Kerja", "Departemen",
                "Hadir", "Telat", "Izin/Cuti", "Menit Telat",
                "Tunjangan", "Potongan", "Total Bersih"
            };
            Color plum = new Color(78, 67, 125);
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
                cell.setBackgroundColor(plum);
                cell.setPadding(6);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
            rupiah.setMaximumFractionDigits(0);

            for (BarisRekapKaryawan row : data) {
                addCell(table, row.nip(), bodyFont, Element.ALIGN_LEFT);
                addCell(table, row.nama(), bodyFont, Element.ALIGN_LEFT);
                addCell(table, row.statusKerja(), bodyFont, Element.ALIGN_LEFT);
                addCell(table, row.departemen(), bodyFont, Element.ALIGN_LEFT);
                addCell(table, String.valueOf(row.totalHadir()), bodyFont, Element.ALIGN_CENTER);
                addCell(table, String.valueOf(row.totalTerlambat()), bodyFont, Element.ALIGN_CENTER);
                addCell(table, String.valueOf(row.totalIzinCuti()), bodyFont, Element.ALIGN_CENTER);
                addCell(table, row.totalMenitTerlambat() + " mnt", bodyFont, Element.ALIGN_RIGHT);
                addCell(table, rupiah.format(row.tunjanganKehadiran()), bodyFont, Element.ALIGN_RIGHT);
                addCell(table, rupiah.format(row.potonganTerlambat()), bodyFont, Element.ALIGN_RIGHT);
                addCell(table, rupiah.format(row.totalBersih()), bodyFont, Element.ALIGN_RIGHT);
            }

            document.add(table);
        } catch (DocumentException e) {
            throw new IllegalStateException("Gagal membuat laporan PDF", e);
        } finally {
            document.close();
        }
        return out.toByteArray();
    }

    private void addCell(PdfPTable table, String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(align);
        cell.setBorderColor(new Color(226, 228, 240));
        table.addCell(cell);
    }
}
