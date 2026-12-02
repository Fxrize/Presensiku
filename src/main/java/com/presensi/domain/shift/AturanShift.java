package com.presensi.domain.shift;

import com.presensi.domain.enums.TipeShift;

import java.time.LocalDateTime;

/**
 * Kontrak aturan jadwal shift (Pilar Polimorfisme 3: Strategy Pattern).
 */
public interface AturanShift {

    TipeShift getTipe();

    String getNamaTampilan();

    HasilEvaluasiMasuk evaluasiCheckIn(LocalDateTime waktuMasuk);

    int hitungMenitLembur(LocalDateTime waktuMasuk, LocalDateTime waktuPulang);
}
