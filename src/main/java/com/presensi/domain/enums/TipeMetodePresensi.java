package com.presensi.domain.enums;

public enum TipeMetodePresensi {
    GPS("Lokasi GPS"),
    QR("Lokasi GPS & QR"),
    WFH("WFH"),
    MANUAL_ADMIN("Koreksi Admin");

    private final String label;

    TipeMetodePresensi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
