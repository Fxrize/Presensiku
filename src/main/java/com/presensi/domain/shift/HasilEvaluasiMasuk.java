package com.presensi.domain.shift;

import com.presensi.domain.enums.StatusKehadiran;

public record HasilEvaluasiMasuk(StatusKehadiran status, int menitTerlambat) {
}
