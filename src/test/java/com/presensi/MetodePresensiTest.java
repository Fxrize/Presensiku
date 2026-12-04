package com.presensi;

import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.TipeShift;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.domain.karyawan.KaryawanMagang;
import com.presensi.domain.karyawan.KaryawanTetap;
import com.presensi.domain.metode.HasilVerifikasi;
import com.presensi.domain.metode.MetodePresensi;
import com.presensi.domain.metode.PermintaanPresensi;
import com.presensi.domain.metode.PresensiGpsGeofence;
import com.presensi.domain.metode.PresensiKoreksiAdmin;
import com.presensi.domain.metode.PresensiQrDinamis;
import com.presensi.domain.metode.PresensiWfh;
import com.presensi.domain.metode.QrTokenService;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetodePresensiTest {

    private final PengaturanKantor kantor = new PengaturanKantor("Kantor Pusat", "Jakarta", -6.2246, 106.8095, 100);
    private final Karyawan tetap = new KaryawanTetap("E1", "Alya", "a@p.id", "h", "Eng", "Dev", RolePengguna.ROLE_KARYAWAN, TipeShift.REGULER, "k1");
    private final Karyawan magang = new KaryawanMagang("E3", "Rafi", "r@p.id", "h", "Eng", "Intern", RolePengguna.ROLE_KARYAWAN, TipeShift.REGULER, "k3");

    @Test
    void testGpsGeofenceDalamDanLuarRadius() {
        MetodePresensi gps = new PresensiGpsGeofence();

        HasilVerifikasi dalam = gps.verifikasi(new PermintaanPresensi(-6.2248, 106.8096, null, null, null), tetap, kantor);
        assertTrue(dalam.valid());

        HasilVerifikasi luar = gps.verifikasi(new PermintaanPresensi(-6.2300, 106.8150, null, null, null), tetap, kantor);
        assertFalse(luar.valid());
    }

    @Test
    void testQrDinamisValidDanTidakValid() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-02T01:00:00Z"), ZoneId.of("Asia/Jakarta"));
        QrTokenService qrService = new QrTokenService(fixedClock);
        MetodePresensi qr = new PresensiQrDinamis(qrService, new PresensiGpsGeofence());

        String tokenAktif = qrService.getTokenAktif();
        assertTrue(qrService.getQrImageBase64().startsWith("data:image/png;base64,"));

        // Dalam radius + QR dinamis aktif -> valid
        HasilVerifikasi sukses = qr.verifikasi(new PermintaanPresensi(-6.2248, 106.8096, tokenAktif, null, null), tetap, kantor);
        assertTrue(sukses.valid());

        // Dalam radius + QR UMP-2026 -> valid
        HasilVerifikasi dummySukses = qr.verifikasi(new PermintaanPresensi(-6.2248, 106.8096, QrTokenService.DUMMY_QR_CODE, null, null), tetap, kantor);
        assertTrue(dummySukses.valid());

        // Di luar radius atau tanpa GPS meski QR benar -> ditolak
        assertFalse(qr.verifikasi(new PermintaanPresensi(-6.2300, 106.8150, QrTokenService.DUMMY_QR_CODE, null, null), tetap, kantor).valid());
        assertFalse(qr.verifikasi(new PermintaanPresensi(null, null, QrTokenService.DUMMY_QR_CODE, null, null), tetap, kantor).valid());

        // Dekoder gambar ZXing tetap teruji untuk fallback kamera
        String dummyDataUri = qrService.getDummyQrImageBase64();
        assertTrue(dummyDataUri.startsWith("data:image/png;base64,"));
        byte[] pngBytes = Base64.getDecoder().decode(dummyDataUri.substring("data:image/png;base64,".length()));
        assertEquals(Optional.of(QrTokenService.DUMMY_QR_CODE), qrService.decodeQrImage(pngBytes));
        assertTrue(qrService.decodeQrImage("bukan-gambar".getBytes()).isEmpty());

        // Dalam radius + QR salah -> ditolak
        HasilVerifikasi gagal = qr.verifikasi(new PermintaanPresensi(-6.2248, 106.8096, "PK-0000", null, null), tetap, kantor);
        assertFalse(gagal.valid());
    }

    @Test
    void testWfhDanKoreksiAdmin() {
        MetodePresensi wfh = new PresensiWfh();
        assertTrue(wfh.verifikasi(new PermintaanPresensi(null, null, null, "Menyelesaikan API modul cuti", null), tetap, kantor).valid());
        assertFalse(wfh.verifikasi(new PermintaanPresensi(null, null, null, "Menyelesaikan API modul cuti", null), magang, kantor).valid());
        assertFalse(wfh.verifikasi(new PermintaanPresensi(null, null, null, "abc", null), tetap, kantor).valid());

        MetodePresensi admin = new PresensiKoreksiAdmin();
        HasilVerifikasi ok = admin.verifikasi(new PermintaanPresensi(null, null, null, null, "Perbaikan kendala sinyal"), tetap, kantor);
        assertTrue(ok.valid());
        assertNotNull(ok.lokasiLabel());
    }
}
