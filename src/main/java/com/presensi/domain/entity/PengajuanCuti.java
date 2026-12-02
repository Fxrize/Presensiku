package com.presensi.domain.entity;

import com.presensi.domain.enums.JenisPengajuanCuti;
import com.presensi.domain.enums.StatusPengajuan;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pengajuan_cuti")
public class PengajuanCuti {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "karyawan_id", nullable = false)
    private Karyawan karyawan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private JenisPengajuanCuti jenis;

    @Column(nullable = false)
    private LocalDate tanggalMulai;

    @Column(nullable = false)
    private LocalDate tanggalSelesai;

    @Column(nullable = false)
    private int jumlahHari;

    @Column(nullable = false, length = 300)
    private String alasan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusPengajuan status = StatusPengajuan.MENUNGGU;

    @Column(length = 120)
    private String diprosesOleh;

    @Column(length = 255)
    private String catatanAdmin;

    @Column(nullable = false)
    private LocalDateTime dibuatPada;

    public PengajuanCuti() {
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

    public JenisPengajuanCuti getJenis() {
        return jenis;
    }

    public void setJenis(JenisPengajuanCuti jenis) {
        this.jenis = jenis;
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(LocalDate tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public LocalDate getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(LocalDate tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public int getJumlahHari() {
        return jumlahHari;
    }

    public void setJumlahHari(int jumlahHari) {
        this.jumlahHari = jumlahHari;
    }

    public String getAlasan() {
        return alasan;
    }

    public void setAlasan(String alasan) {
        this.alasan = alasan;
    }

    public StatusPengajuan getStatus() {
        return status;
    }

    public void setStatus(StatusPengajuan status) {
        this.status = status;
    }

    public String getDiprosesOleh() {
        return diprosesOleh;
    }

    public void setDiprosesOleh(String diprosesOleh) {
        this.diprosesOleh = diprosesOleh;
    }

    public String getCatatanAdmin() {
        return catatanAdmin;
    }

    public void setCatatanAdmin(String catatanAdmin) {
        this.catatanAdmin = catatanAdmin;
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }

    public void setDibuatPada(LocalDateTime dibuatPada) {
        this.dibuatPada = dibuatPada;
    }
}
