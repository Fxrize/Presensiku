package com.presensi.domain.enums;

public enum JenisPengajuanCuti {
    CUTI_TAHUNAN("Cuti Tahunan"),
    IZIN("Izin"),
    SAKIT("Sakit");

    private final String label;

    JenisPengajuanCuti(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
