package com.presensi;

import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.shift.AturanShift;
import com.presensi.domain.shift.HasilEvaluasiMasuk;
import com.presensi.domain.shift.ShiftFleksibel;
import com.presensi.domain.shift.ShiftMalam;
import com.presensi.domain.shift.ShiftReguler;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AturanShiftTest {

    @Test
    void testShiftRegulerTepatWaktuDanTerlambat() {
        AturanShift shift = new ShiftReguler();
        LocalDate tgl = LocalDate.of(2026, 12, 2);

        HasilEvaluasiMasuk tepat = shift.evaluasiCheckIn(tgl.atTime(8, 10));
        assertEquals(StatusKehadiran.HADIR, tepat.status());
        assertEquals(0, tepat.menitTerlambat());

        HasilEvaluasiMasuk telat = shift.evaluasiCheckIn(tgl.atTime(8, 25));
        assertEquals(StatusKehadiran.TERLAMBAT, telat.status());
        assertEquals(25, telat.menitTerlambat());

        int lembur = shift.hitungMenitLembur(tgl.atTime(8, 0), tgl.atTime(18, 30));
        assertEquals(90, lembur);
    }

    @Test
    void testShiftMalamLintasHari() {
        AturanShift shift = new ShiftMalam();
        LocalDate tgl = LocalDate.of(2026, 12, 2);

        HasilEvaluasiMasuk masuk = shift.evaluasiCheckIn(tgl.atTime(22, 10));
        assertEquals(StatusKehadiran.HADIR, masuk.status());

        HasilEvaluasiMasuk masukDiniHari = shift.evaluasiCheckIn(tgl.plusDays(1).atTime(0, 10));
        assertEquals(StatusKehadiran.TERLAMBAT, masukDiniHari.status());
        assertEquals(130, masukDiniHari.menitTerlambat());

        int lembur = shift.hitungMenitLembur(tgl.atTime(22, 0), tgl.plusDays(1).atTime(7, 0));
        assertEquals(60, lembur);
    }

    @Test
    void testShiftFleksibelSelaluHadir() {
        AturanShift shift = new ShiftFleksibel();
        LocalDate tgl = LocalDate.of(2026, 12, 2);

        HasilEvaluasiMasuk masukSiang = shift.evaluasiCheckIn(tgl.atTime(10, 30));
        assertEquals(StatusKehadiran.HADIR, masukSiang.status());
        assertEquals(0, masukSiang.menitTerlambat());

        int lembur = shift.hitungMenitLembur(tgl.atTime(10, 0), tgl.atTime(19, 30));
        assertEquals(90, lembur);
    }
}
