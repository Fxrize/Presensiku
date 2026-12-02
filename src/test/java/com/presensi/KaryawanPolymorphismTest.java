package com.presensi;

import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.TipeShift;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.domain.karyawan.KaryawanKontrak;
import com.presensi.domain.karyawan.KaryawanMagang;
import com.presensi.domain.karyawan.KaryawanTetap;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KaryawanPolymorphismTest {

    @Test
    void testPolimorfismeTunjanganPotonganWfhDanCuti() {
        Karyawan tetap = new KaryawanTetap("E1", "Alya", "a@p.id", "h", "Eng", "Dev", RolePengguna.ROLE_KARYAWAN, TipeShift.REGULER, "k1");
        Karyawan kontrak = new KaryawanKontrak("E2", "Dimas", "d@p.id", "h", "Des", "UI", RolePengguna.ROLE_KARYAWAN, TipeShift.FLEKSIBEL, "k2");
        Karyawan magang = new KaryawanMagang("E3", "Rafi", "r@p.id", "h", "Eng", "Intern", RolePengguna.ROLE_KARYAWAN, TipeShift.REGULER, "k3");

        List<Karyawan> daftar = List.of(tetap, kontrak, magang);

        assertEquals(750_000L, daftar.get(0).hitungTunjanganKehadiran(18));
        assertEquals(450_000L, daftar.get(1).hitungTunjanganKehadiran(18));
        assertEquals(270_000L, daftar.get(2).hitungTunjanganKehadiran(18));

        assertEquals(40_000L, daftar.get(0).hitungPotonganTerlambat(20));
        assertEquals(30_000L, daftar.get(1).hitungPotonganTerlambat(20));
        assertEquals(0L, daftar.get(2).hitungPotonganTerlambat(20));

        assertTrue(tetap.bolehWfh());
        assertTrue(kontrak.bolehWfh());
        assertFalse(magang.bolehWfh());

        assertEquals(12, tetap.getKuotaCutiTahunan());
        assertEquals(6, kontrak.getKuotaCutiTahunan());
        assertEquals(3, magang.getKuotaCutiTahunan());
    }
}
