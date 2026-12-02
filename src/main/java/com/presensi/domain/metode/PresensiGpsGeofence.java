package com.presensi.domain.metode;

import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.karyawan.Karyawan;
import org.springframework.stereotype.Component;

@Component
public class PresensiGpsGeofence implements MetodePresensi {

    private static final double EARTH_RADIUS_METERS = 6_371_000.0;

    @Override
    public TipeMetodePresensi getTipe() {
        return TipeMetodePresensi.GPS;
    }

    @Override
    public String getLabelTampilan() {
        return "Lokasi GPS";
    }

    @Override
    public HasilVerifikasi verifikasi(PermintaanPresensi req, Karyawan karyawan, PengaturanKantor kantor) {
        if (req.latitude() == null || req.longitude() == null) {
            return HasilVerifikasi.gagal("Koordinat lokasi GPS wajib dikirimkan.", null);
        }
        int jarakMeter = hitungJarakMeter(
                req.latitude(),
                req.longitude(),
                kantor.getLatitude(),
                kantor.getLongitude()
        );
        if (jarakMeter > kantor.getRadiusMeter()) {
            return HasilVerifikasi.gagal(
                    "Check-In ditolak: posisi Anda berjarak " + jarakMeter + "m dari kantor (batas maksimal "
                            + kantor.getRadiusMeter() + "m).",
                    jarakMeter
            );
        }
        return HasilVerifikasi.sukses(
                "Lokasi terverifikasi dalam radius kantor (" + jarakMeter + "m).",
                jarakMeter,
                kantor.getNamaKantor() + " (" + jarakMeter + "m)"
        );
    }

    public int hitungJarakMeter(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return (int) Math.round(EARTH_RADIUS_METERS * c);
    }
}
