package com.presensi.domain.enums;

public enum RolePengguna {
    ROLE_ADMIN("Admin HR"),
    ROLE_KARYAWAN("Karyawan");

    private final String label;

    RolePengguna(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
