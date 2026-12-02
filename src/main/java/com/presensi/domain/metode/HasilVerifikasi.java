package com.presensi.domain.metode;

public record HasilVerifikasi(
        boolean valid,
        String pesan,
        Integer jarakMeter,
        String lokasiLabel
) {
    public static HasilVerifikasi sukses(String pesan, Integer jarakMeter, String lokasiLabel) {
        return new HasilVerifikasi(true, pesan, jarakMeter, lokasiLabel);
    }

    public static HasilVerifikasi gagal(String pesan, Integer jarakMeter) {
        return new HasilVerifikasi(false, pesan, jarakMeter, null);
    }
}
