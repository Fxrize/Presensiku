package com.presensi.domain.karyawan;

import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.TipeShift;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Kelas abstrak dasar untuk seluruh jenis karyawan (Pilar Polimorfisme 1: Inheritance).
 * Setiap subkelas menentukan perhitungan tunjangan kehadiran, potongan keterlambatan,
 * hak WFH, dan kuota cuti tahunan secara polimorfik.
 */
@Entity
@Table(name = "karyawan")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe_karyawan")
public abstract class Karyawan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String nip;

    @Column(nullable = false, length = 120)
    private String nama;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 80)
    private String departemen;

    @Column(nullable = false, length = 80)
    private String jabatan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RolePengguna role = RolePengguna.ROLE_KARYAWAN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipeShift tipeShift = TipeShift.REGULER;

    @Column(nullable = false)
    private int sisaCuti;

    @Column(nullable = false, length = 20)
    private String avatarKey = "k1";

    @Column(length = 255)
    private String fotoProfilPath;

    @Column(nullable = false)
    private boolean aktif = true;

    protected Karyawan() {
    }

    protected Karyawan(String nip, String nama, String email, String passwordHash,
                       String departemen, String jabatan, RolePengguna role,
                       TipeShift tipeShift, String avatarKey) {
        this.nip = nip;
        this.nama = nama;
        this.email = email;
        this.passwordHash = passwordHash;
        this.departemen = departemen;
        this.jabatan = jabatan;
        this.role = role;
        this.tipeShift = tipeShift;
        this.avatarKey = avatarKey != null ? avatarKey : "k1";
        this.sisaCuti = getKuotaCutiTahunan();
        this.aktif = true;
    }

    public abstract String getLabelStatusKerja();

    public abstract String getKodeTipe();

    public abstract String getWarnaStatus();

    public abstract long hitungTunjanganKehadiran(int totalHadirBulanIni);

    public abstract long hitungPotonganTerlambat(int totalMenitTerlambat);

    public abstract boolean bolehWfh();

    public abstract int getKuotaCutiTahunan();

    public abstract String getDeskripsiTunjangan();

    public boolean isAdmin() {
        return RolePengguna.ROLE_ADMIN.equals(this.role);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getDepartemen() {
        return departemen;
    }

    public void setDepartemen(String departemen) {
        this.departemen = departemen;
    }

    public String getJabatan() {
        return jabatan;
    }

    public void setJabatan(String jabatan) {
        this.jabatan = jabatan;
    }

    public RolePengguna getRole() {
        return role;
    }

    public void setRole(RolePengguna role) {
        this.role = role;
    }

    public TipeShift getTipeShift() {
        return tipeShift;
    }

    public void setTipeShift(TipeShift tipeShift) {
        this.tipeShift = tipeShift;
    }

    public int getSisaCuti() {
        return sisaCuti;
    }

    public void setSisaCuti(int sisaCuti) {
        this.sisaCuti = Math.max(0, sisaCuti);
    }

    public String getAvatarKey() {
        return avatarKey;
    }

    public void setAvatarKey(String avatarKey) {
        this.avatarKey = avatarKey;
    }

    public String getFotoProfilPath() {
        return fotoProfilPath;
    }

    public void setFotoProfilPath(String fotoProfilPath) {
        this.fotoProfilPath = fotoProfilPath;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
