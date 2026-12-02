package com.presensi.domain.laporan;

import com.presensi.domain.enums.FormatLaporan;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Component
public class ExcelReportExporter implements ReportExporter {

    @Override
    public FormatLaporan getFormat() {
        return FormatLaporan.EXCEL;
    }

    @Override
    public String getContentType() {
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }

    @Override
    public String getFileExtension() {
        return "xlsx";
    }

    @Override
    public byte[] export(String judulPeriode, List<BarisRekapKaryawan> data) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Rekap Presensi");

            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 13);
            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Laporan Rekap Presensi Karyawan - " + judulPeriode);
            titleCell.setCellStyle(titleStyle);

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.VIOLET.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            String[] headers = {
                "NIP", "Nama", "Status Kerja", "Departemen", "Jadwal Shift",
                "Hadir", "Terlambat", "Izin / Cuti", "Menit Terlambat",
                "Tunjangan Kehadiran", "Potongan Terlambat", "Total Bersih"
            };

            Row headerRow = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 3;
            for (BarisRekapKaryawan r : data) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(r.nip());
                row.createCell(1).setCellValue(r.nama());
                row.createCell(2).setCellValue(r.statusKerja());
                row.createCell(3).setCellValue(r.departemen());
                row.createCell(4).setCellValue(r.jadwalShift());
                row.createCell(5).setCellValue(r.totalHadir());
                row.createCell(6).setCellValue(r.totalTerlambat());
                row.createCell(7).setCellValue(r.totalIzinCuti());
                row.createCell(8).setCellValue(r.totalMenitTerlambat());
                row.createCell(9).setCellValue(r.tunjanganKehadiran());
                row.createCell(10).setCellValue(r.potonganTerlambat());
                row.createCell(11).setCellValue(r.totalBersih());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membuat laporan Excel", e);
        }
    }
}
