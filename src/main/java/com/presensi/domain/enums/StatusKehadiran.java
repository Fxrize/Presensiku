package com.presensi.domain.enums;

public enum StatusKehadiran {
    HADIR("Hadir"),
    TERLAMBAT("Terlambat"),
    IZIN("Izin"),
    CUTI("Cuti"),
    ALPHA("Alpha");

    private final String label;

    StatusKehadiran(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
