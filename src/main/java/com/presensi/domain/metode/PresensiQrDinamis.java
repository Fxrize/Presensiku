package com.presensi.domain.metode;

import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.karyawan.Karyawan;
import org.springframework.stereotype.Component;

@Component
public class PresensiQrDinamis implements MetodePresensi {

    private final QrTokenService qrTokenService;

    public PresensiQrDinamis(QrTokenService qrTokenService) {
        this.qrTokenService = qrTokenService;
    }

    @Override
    public TipeMetodePresensi getTipe() {
        return TipeMetodePresensi.QR;
    }

    @Override
    public String getLabelTampilan() {
        return "Kode QR";
    }

    @Override
    public HasilVerifikasi verifikasi(PermintaanPresensi req, Karyawan karyawan, PengaturanKantor kantor) {
        if (!qrTokenService.isValid(req.qrToken())) {
            return HasilVerifikasi.gagal(
                    "Kode QR tidak valid atau sudah kedaluwarsa. Periksa kode QR terbaru di layar.",
                    null
            );
        }
        return HasilVerifikasi.sukses(
                "Kode QR terverifikasi.",
                0,
                kantor.getNamaKantor() + " (QR)"
        );
    }
}
