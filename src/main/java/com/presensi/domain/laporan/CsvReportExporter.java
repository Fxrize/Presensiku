package com.presensi.domain.laporan;

import com.presensi.domain.enums.FormatLaporan;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class CsvReportExporter implements ReportExporter {

    @Override
    public FormatLaporan getFormat() {
        return FormatLaporan.CSV;
    }

    @Override
    public String getContentType() {
        return "text/csv; charset=UTF-8";
    }

    @Override
    public String getFileExtension() {
        return "csv";
    }

    @Override
    public byte[] export(String judulPeriode, List<BarisRekapKaryawan> data) {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("Periode,").append(escape(judulPeriode)).append('\n');
        sb.append("NIP,Nama,Status Kerja,Departemen,Jadwal Shift,Hadir,Terlambat,Izin/Cuti,Menit Terlambat,Tunjangan Kehadiran,Potongan Terlambat,Total Bersih\n");

        for (BarisRekapKaryawan r : data) {
            sb.append(escape(r.nip())).append(',')
              .append(escape(r.nama())).append(',')
              .append(escape(r.statusKerja())).append(',')
              .append(escape(r.departemen())).append(',')
              .append(escape(r.jadwalShift())).append(',')
              .append(r.totalHadir()).append(',')
              .append(r.totalTerlambat()).append(',')
              .append(r.totalIzinCuti()).append(',')
              .append(r.totalMenitTerlambat()).append(',')
              .append(r.tunjanganKehadiran()).append(',')
              .append(r.potonganTerlambat()).append(',')
              .append(r.totalBersih()).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replace("\"", "\"\"");
        if (sanitized.contains(",") || sanitized.contains("\"") || sanitized.contains("\n")) {
            return "\"" + sanitized + "\"";
        }
        return sanitized;
    }
}
