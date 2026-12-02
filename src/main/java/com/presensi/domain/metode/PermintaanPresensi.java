package com.presensi.domain.metode;

public record PermintaanPresensi(
        Double latitude,
        Double longitude,
        String qrToken,
        String catatan,
        String alasanAdmin
) {
}
