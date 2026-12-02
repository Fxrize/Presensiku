package com.presensi.domain.karyawan;

import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.TipeShift;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("TETAP")
public class KaryawanTetap extends Karyawan {

    public KaryawanTetap() {
        super();
    }

    public KaryawanTetap(String nip, String nama, String email, String passwordHash,
                         String departemen, String jabatan, RolePengguna role,
                         TipeShift tipeShift, String avatarKey) {
        super(nip, nama, email, passwordHash, departemen, jabatan, role, tipeShift, avatarKey);
    }

    @Override
    public String getLabelStatusKerja() {
        return "Karyawan Tetap";
    }

    @Override
    public String getKodeTipe() {
        return "TETAP";
    }

    @Override
    public String getWarnaStatus() {
        return "#15803D";
    }

    @Override
    public long hitungTunjanganKehadiran(int totalHadirBulanIni) {
        if (totalHadirBulanIni <= 0) {
            return 0L;
        }
        return totalHadirBulanIni >= 15 ? 750_000L : totalHadirBulanIni * 35_000L;
    }

    @Override
    public long hitungPotonganTerlambat(int totalMenitTerlambat) {
        if (totalMenitTerlambat <= 0) {
            return 0L;
        }
        return totalMenitTerlambat * 2_000L;
    }

    @Override
    public boolean bolehWfh() {
        return true;
    }

    @Override
    public int getKuotaCutiTahunan() {
        return 12;
    }

    @Override
    public String getDeskripsiTunjangan() {
        return "Rp 750.000 / bulan (minimal 15 hari hadir)";
    }
}
