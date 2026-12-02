package com.presensi.domain.laporan;

import com.presensi.domain.enums.FormatLaporan;

import java.util.List;

/**
 * Kontrak export laporan presensi (Pilar Polimorfisme 4: Strategy Pattern).
 */
public interface ReportExporter {

    FormatLaporan getFormat();

    String getContentType();

    String getFileExtension();

    byte[] export(String judulPeriode, List<BarisRekapKaryawan> data);
}
