package com.presensi.domain.enums;

public enum FormatLaporan {
    PDF("PDF"),
    EXCEL("Excel"),
    CSV("CSV");

    private final String label;

    FormatLaporan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
