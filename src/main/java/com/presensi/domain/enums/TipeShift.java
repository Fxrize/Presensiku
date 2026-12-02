package com.presensi.domain.enums;

public enum TipeShift {
    REGULER("Shift Reguler (08:00 - 17:00)"),
    MALAM("Shift Malam (22:00 - 06:00)"),
    FLEKSIBEL("Shift Fleksibel (Min. 8 jam)");

    private final String label;

    TipeShift(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
