package com.presensi.domain.shift;

import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.enums.TipeShift;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class ShiftReguler implements AturanShift {

    private static final LocalTime JAM_MASUK = LocalTime.of(8, 0);
    private static final LocalTime JAM_PULANG = LocalTime.of(17, 0);
    private static final int TOLERANSI_MENIT = 10;

    @Override
    public TipeShift getTipe() {
        return TipeShift.REGULER;
    }

    @Override
    public String getNamaTampilan() {
        return "Shift Reguler (08:00 - 17:00)";
    }

    @Override
    public HasilEvaluasiMasuk evaluasiCheckIn(LocalDateTime waktuMasuk) {
        LocalDateTime jadwalMasuk = waktuMasuk.toLocalDate().atTime(JAM_MASUK);
        LocalDateTime batasToleransi = jadwalMasuk.plusMinutes(TOLERANSI_MENIT);
        if (!waktuMasuk.isAfter(batasToleransi)) {
            return new HasilEvaluasiMasuk(StatusKehadiran.HADIR, 0);
        }
        int menitTerlambat = (int) Duration.between(jadwalMasuk, waktuMasuk).toMinutes();
        return new HasilEvaluasiMasuk(StatusKehadiran.TERLAMBAT, Math.max(1, menitTerlambat));
    }

    @Override
    public int hitungMenitLembur(LocalDateTime waktuMasuk, LocalDateTime waktuPulang) {
        if (waktuMasuk == null || waktuPulang == null) {
            return 0;
        }
        LocalDateTime jadwalPulang = waktuMasuk.toLocalDate().atTime(JAM_PULANG);
        if (!waktuPulang.isAfter(jadwalPulang)) {
            return 0;
        }
        return (int) Duration.between(jadwalPulang, waktuPulang).toMinutes();
    }
}
