package com.presensi.domain.karyawan;

import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.TipeShift;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("KONTRAK")
public class KaryawanKontrak extends Karyawan {

    public KaryawanKontrak() {
        super();
    }

    public KaryawanKontrak(String nip, String nama, String email, String passwordHash,
                           String departemen, String jabatan, RolePengguna role,
                           TipeShift tipeShift, String avatarKey) {
        super(nip, nama, email, passwordHash, departemen, jabatan, role, tipeShift, avatarKey);
    }

    @Override
    public String getLabelStatusKerja() {
        return "Karyawan Kontrak";
    }

    @Override
    public String getKodeTipe() {
        return "KONTRAK";
    }

    @Override
    public String getWarnaStatus() {
        return "#4E437D";
    }

    @Override
    public long hitungTunjanganKehadiran(int totalHadirBulanIni) {
        if (totalHadirBulanIni <= 0) {
            return 0L;
        }
        return totalHadirBulanIni * 25_000L;
    }

    @Override
    public long hitungPotonganTerlambat(int totalMenitTerlambat) {
        if (totalMenitTerlambat <= 0) {
            return 0L;
        }
        return totalMenitTerlambat * 1_500L;
    }

    @Override
    public boolean bolehWfh() {
        return true;
    }

    @Override
    public int getKuotaCutiTahunan() {
        return 6;
    }

    @Override
    public String getDeskripsiTunjangan() {
        return "Rp 25.000 / hari hadir";
    }
}
