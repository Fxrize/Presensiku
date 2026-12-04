package com.presensi.domain.metode;

import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.karyawan.Karyawan;
import org.springframework.stereotype.Component;

@Component
public class PresensiQrDinamis implements MetodePresensi {

    private final QrTokenService qrTokenService;
    private final PresensiGpsGeofence gpsGeofence;

    public PresensiQrDinamis(QrTokenService qrTokenService, PresensiGpsGeofence gpsGeofence) {
        this.qrTokenService = qrTokenService;
        this.gpsGeofence = gpsGeofence;
    }

    @Override
    public TipeMetodePresensi getTipe() {
        return TipeMetodePresensi.QR;
    }

    @Override
    public String getLabelTampilan() {
        return "Lokasi GPS & QR";
    }

    @Override
    public HasilVerifikasi verifikasi(PermintaanPresensi req, Karyawan karyawan, PengaturanKantor kantor) {
        HasilVerifikasi hasilGps = gpsGeofence.verifikasi(req, karyawan, kantor);
        if (!hasilGps.valid()) {
            return hasilGps;
        }
        if (!qrTokenService.isValid(req.qrToken())) {
            return HasilVerifikasi.gagal(
                    "Kode QR tidak valid atau sudah kedaluwarsa. Pindai ulang kode QR kampus.",
                    hasilGps.jarakMeter()
            );
        }
        return HasilVerifikasi.sukses(
                "Lokasi GPS (" + hasilGps.jarakMeter() + "m) dan Kode QR terverifikasi.",
                hasilGps.jarakMeter(),
                kantor.getNamaKantor() + " (" + hasilGps.jarakMeter() + "m, QR)"
        );
    }
}
