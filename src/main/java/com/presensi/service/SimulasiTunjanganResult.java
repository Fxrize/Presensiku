package com.presensi.service;

public record SimulasiTunjanganResult(
        String statusKerja,
        String jadwalShift,
        String tunjanganKehadiran,
        String potonganTerlambat,
        String hakWfhDanCuti,
        String statusKehadiran
) {
}
