package com.presensi.domain.karyawan;

import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.TipeShift;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("MAGANG")
public class KaryawanMagang extends Karyawan {

    public KaryawanMagang() {
        super();
    }

    public KaryawanMagang(String nip, String nama, String email, String passwordHash,
                          String departemen, String jabatan, RolePengguna role,
                          TipeShift tipeShift, String avatarKey) {
        super(nip, nama, email, passwordHash, departemen, jabatan, role, tipeShift, avatarKey);
    }

    @Override
    public String getLabelStatusKerja() {
        return "Karyawan Magang";
    }

    @Override
    public String getKodeTipe() {
        return "MAGANG";
    }

    @Override
    public String getWarnaStatus() {
        return "#F5B400";
    }

    @Override
    public long hitungTunjanganKehadiran(int totalHadirBulanIni) {
        if (totalHadirBulanIni <= 0) {
            return 0L;
        }
        return totalHadirBulanIni * 15_000L;
    }

    @Override
    public long hitungPotonganTerlambat(int totalMenitTerlambat) {
        return 0L;
    }

    @Override
    public boolean bolehWfh() {
        return false;
    }

    @Override
    public int getKuotaCutiTahunan() {
        return 3;
    }

    @Override
    public String getDeskripsiTunjangan() {
        return "Uang saku Rp 15.000 / hari hadir (bebas potongan)";
    }
}
