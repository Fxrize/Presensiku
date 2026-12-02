package com.presensi;

import com.presensi.domain.laporan.BarisRekapKaryawan;
import com.presensi.domain.laporan.CsvReportExporter;
import com.presensi.domain.laporan.ExcelReportExporter;
import com.presensi.domain.laporan.PdfReportExporter;
import com.presensi.domain.laporan.ReportExporter;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportExporterTest {

    private final List<BarisRekapKaryawan> sampleData = List.of(
            new BarisRekapKaryawan("EMP-001", "Alya Rahma", "Karyawan Tetap", "Engineering", "Shift Reguler", 20, 0, 0, 0, 750_000, 0, 750_000),
            new BarisRekapKaryawan("EMP-004", "Dimas Nugraha", "Karyawan Kontrak", "Design", "Shift Fleksibel", 18, 2, 1, 30, 450_000, 45_000, 405_000)
    );

    @Test
    void testPdfExcelDanCsvExporterMenghasilkanFileValid() {
        ReportExporter pdf = new PdfReportExporter();
        byte[] pdfBytes = pdf.export("Desember 2026", sampleData);
        assertTrue(pdfBytes.length > 100);
        assertTrue(new String(pdfBytes, 0, 4, StandardCharsets.US_ASCII).equals("%PDF"));

        ReportExporter excel = new ExcelReportExporter();
        byte[] xlsxBytes = excel.export("Desember 2026", sampleData);
        assertTrue(xlsxBytes.length > 100);
        assertTrue(xlsxBytes[0] == 'P' && xlsxBytes[1] == 'K');

        ReportExporter csv = new CsvReportExporter();
        byte[] csvBytes = csv.export("Desember 2026", sampleData);
        String csvText = new String(csvBytes, StandardCharsets.UTF_8);
        assertTrue(csvText.contains("Alya Rahma"));
        assertTrue(csvText.contains("Dimas Nugraha"));
    }
}
