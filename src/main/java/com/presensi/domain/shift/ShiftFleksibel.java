package com.presensi.domain.shift;

import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.enums.TipeShift;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class ShiftFleksibel implements AturanShift {

    private static final int DURASI_WAJIB_MENIT = 480;

    @Override
    public TipeShift getTipe() {
        return TipeShift.FLEKSIBEL;
    }

    @Override
    public String getNamaTampilan() {
        return "Shift Fleksibel (Min. 8 jam)";
    }

    @Override
    public HasilEvaluasiMasuk evaluasiCheckIn(LocalDateTime waktuMasuk) {
        return new HasilEvaluasiMasuk(StatusKehadiran.HADIR, 0);
    }

    @Override
    public int hitungMenitLembur(LocalDateTime waktuMasuk, LocalDateTime waktuPulang) {
        if (waktuMasuk == null || waktuPulang == null || !waktuPulang.isAfter(waktuMasuk)) {
            return 0;
        }
        long durasiKerja = Duration.between(waktuMasuk, waktuPulang).toMinutes();
        return durasiKerja > DURASI_WAJIB_MENIT ? (int) (durasiKerja - DURASI_WAJIB_MENIT) : 0;
    }
}
