package com.presensi.domain.laporan;

public record BarisRekapKaryawan(
        String nip,
        String nama,
        String statusKerja,
        String departemen,
        String jadwalShift,
        int totalHadir,
        int totalTerlambat,
        int totalIzinCuti,
        int totalMenitTerlambat,
        long tunjanganKehadiran,
        long potonganTerlambat,
        long totalBersih
) {
}
