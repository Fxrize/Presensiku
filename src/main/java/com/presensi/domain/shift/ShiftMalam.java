package com.presensi.domain.shift;

import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.enums.TipeShift;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class ShiftMalam implements AturanShift {

    private static final LocalTime JAM_MASUK = LocalTime.of(22, 0);
    private static final int TOLERANSI_MENIT = 15;
    private static final int DURASI_STANDAR_MENIT = 480;

    @Override
    public TipeShift getTipe() {
        return TipeShift.MALAM;
    }

    @Override
    public String getNamaTampilan() {
        return "Shift Malam (22:00 - 06:00)";
    }

    @Override
    public HasilEvaluasiMasuk evaluasiCheckIn(LocalDateTime waktuMasuk) {
        // Jika masuk dini hari sebelum jam 06:00, dihitung terlambat dari jadwal jam 22:00 hari sebelumnya
        LocalDateTime jadwalMasuk = waktuMasuk.toLocalTime().isBefore(LocalTime.of(6, 0))
                ? waktuMasuk.toLocalDate().minusDays(1).atTime(JAM_MASUK)
                : waktuMasuk.toLocalDate().atTime(JAM_MASUK);

        LocalDateTime batasToleransi = jadwalMasuk.plusMinutes(TOLERANSI_MENIT);
        if (!waktuMasuk.isAfter(batasToleransi)) {
            return new HasilEvaluasiMasuk(StatusKehadiran.HADIR, 0);
        }
        int menitTerlambat = (int) Duration.between(jadwalMasuk, waktuMasuk).toMinutes();
        return new HasilEvaluasiMasuk(StatusKehadiran.TERLAMBAT, Math.max(1, menitTerlambat));
    }

    @Override
    public int hitungMenitLembur(LocalDateTime waktuMasuk, LocalDateTime waktuPulang) {
        if (waktuMasuk == null || waktuPulang == null || !waktuPulang.isAfter(waktuMasuk)) {
            return 0;
        }
        long durasiKerja = Duration.between(waktuMasuk, waktuPulang).toMinutes();
        return durasiKerja > DURASI_STANDAR_MENIT ? (int) (durasiKerja - DURASI_STANDAR_MENIT) : 0;
    }
}
