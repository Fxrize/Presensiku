package com.presensi.domain.metode;

import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.karyawan.Karyawan;
import org.springframework.stereotype.Component;

@Component
public class PresensiKoreksiAdmin implements MetodePresensi {

    @Override
    public TipeMetodePresensi getTipe() {
        return TipeMetodePresensi.MANUAL_ADMIN;
    }

    @Override
    public String getLabelTampilan() {
        return "Koreksi Admin";
    }

    @Override
    public HasilVerifikasi verifikasi(PermintaanPresensi req, Karyawan karyawan, PengaturanKantor kantor) {
        if (req.alasanAdmin() == null || req.alasanAdmin().trim().length() < 5) {
            return HasilVerifikasi.gagal(
                    "Alasan koreksi presensi wajib diisi minimal 5 karakter.",
                    null
            );
        }
        return HasilVerifikasi.sukses(
                "Koreksi admin terverifikasi.",
                null,
                "Koreksi Admin HR"
        );
    }
}
