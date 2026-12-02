package com.presensi.domain.metode;

import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.karyawan.Karyawan;
import org.springframework.stereotype.Component;

@Component
public class PresensiWfh implements MetodePresensi {

    @Override
    public TipeMetodePresensi getTipe() {
        return TipeMetodePresensi.WFH;
    }

    @Override
    public String getLabelTampilan() {
        return "WFH";
    }

    @Override
    public HasilVerifikasi verifikasi(PermintaanPresensi req, Karyawan karyawan, PengaturanKantor kantor) {
        if (!karyawan.bolehWfh()) {
            return HasilVerifikasi.gagal(
                    "Status " + karyawan.getLabelStatusKerja() + " wajib hadir di kantor (tidak diizinkan WFH).",
                    null
            );
        }
        if (req.catatan() == null || req.catatan().trim().length() < 5) {
            return HasilVerifikasi.gagal(
                    "Rencana kerja harian wajib diisi minimal 5 karakter untuk presensi WFH.",
                    null
            );
        }
        return HasilVerifikasi.sukses(
                "Presensi WFH disetujui.",
                null,
                "Lokasi Jarak Jauh (WFH)"
        );
    }
}
