package com.presensi.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String aktor;

    @Column(nullable = false, length = 60)
    private String aksi;

    @Column(nullable = false, length = 300)
    private String ringkasan;

    @Column(nullable = false)
    private LocalDateTime waktu;

    @Column(name = "target_karyawan_id")
    private Long targetKaryawanId;

    public AuditLog() {
    }

    public AuditLog(String aktor, String aksi, String ringkasan, LocalDateTime waktu) {
        this(aktor, aksi, ringkasan, waktu, null);
    }

    public AuditLog(String aktor, String aksi, String ringkasan, LocalDateTime waktu, Long targetKaryawanId) {
        this.aktor = aktor;
        this.aksi = aksi;
        this.ringkasan = ringkasan;
        this.waktu = waktu;
        this.targetKaryawanId = targetKaryawanId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAktor() {
        return aktor;
    }

    public void setAktor(String aktor) {
        this.aktor = aktor;
    }

    public String getAksi() {
        return aksi;
    }

    public void setAksi(String aksi) {
        this.aksi = aksi;
    }

    public String getRingkasan() {
        return ringkasan;
    }

    public void setRingkasan(String ringkasan) {
        this.ringkasan = ringkasan;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public void setWaktu(LocalDateTime waktu) {
        this.waktu = waktu;
    }

    public Long getTargetKaryawanId() {
        return targetKaryawanId;
    }

    public void setTargetKaryawanId(Long targetKaryawanId) {
        this.targetKaryawanId = targetKaryawanId;
    }
}
