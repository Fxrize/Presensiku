package com.presensi.domain.entity;

import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.karyawan.Karyawan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "presensi",
    uniqueConstraints = @UniqueConstraint(name = "uk_presensi_karyawan_tanggal", columnNames = {"karyawan_id", "tanggal"})
)
public class Presensi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "karyawan_id", nullable = false)
    private Karyawan karyawan;

    @Column(nullable = false)
    private LocalDate tanggal;

    private LocalDateTime waktuMasuk;

    private LocalDateTime waktuPulang;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipeMetodePresensi metode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusKehadiran status;

    @Column(nullable = false)
    private int menitTerlambat;

    @Column(nullable = false)
    private int menitLembur;

    private Integer jarakMeter;

    @Column(length = 300)
    private String catatan;

    @Column(length = 120)
    private String lokasiLabel;

    public Presensi() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Karyawan getKaryawan() {
        return karyawan;
    }

    public void setKaryawan(Karyawan karyawan) {
        this.karyawan = karyawan;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public LocalDateTime getWaktuMasuk() {
        return waktuMasuk;
    }

    public void setWaktuMasuk(LocalDateTime waktuMasuk) {
        this.waktuMasuk = waktuMasuk;
    }

    public LocalDateTime getWaktuPulang() {
        return waktuPulang;
    }

    public void setWaktuPulang(LocalDateTime waktuPulang) {
        this.waktuPulang = waktuPulang;
    }

    public TipeMetodePresensi getMetode() {
        return metode;
    }

    public void setMetode(TipeMetodePresensi metode) {
        this.metode = metode;
    }

    public StatusKehadiran getStatus() {
        return status;
    }

    public void setStatus(StatusKehadiran status) {
        this.status = status;
    }

    public int getMenitTerlambat() {
        return menitTerlambat;
    }

    public void setMenitTerlambat(int menitTerlambat) {
        this.menitTerlambat = menitTerlambat;
    }

    public int getMenitLembur() {
        return menitLembur;
    }

    public void setMenitLembur(int menitLembur) {
        this.menitLembur = menitLembur;
    }

    public Integer getJarakMeter() {
        return jarakMeter;
    }

    public void setJarakMeter(Integer jarakMeter) {
        this.jarakMeter = jarakMeter;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public String getLokasiLabel() {
        return lokasiLabel;
    }

    public void setLokasiLabel(String lokasiLabel) {
        this.lokasiLabel = lokasiLabel;
    }
}
