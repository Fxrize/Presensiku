package com.presensi.domain.metode;

import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.karyawan.Karyawan;

/**
 * Kontrak strategi verifikasi presensi (Pilar Polimorfisme 2: Strategy Pattern).
 */
public interface MetodePresensi {

    TipeMetodePresensi getTipe();

    String getLabelTampilan();

    HasilVerifikasi verifikasi(PermintaanPresensi req, Karyawan karyawan, PengaturanKantor kantor);
}
