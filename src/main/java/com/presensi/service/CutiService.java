package com.presensi.service;

import com.presensi.domain.entity.AuditLog;
import com.presensi.domain.entity.PengajuanCuti;
import com.presensi.domain.entity.Presensi;
import com.presensi.domain.enums.JenisPengajuanCuti;
import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.enums.StatusPengajuan;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.repository.AuditLogRepository;
import com.presensi.repository.KaryawanRepository;
import com.presensi.repository.PengajuanCutiRepository;
import com.presensi.repository.PresensiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class CutiService {

    private final PengajuanCutiRepository cutiRepository;
    private final KaryawanRepository karyawanRepository;
    private final PresensiRepository presensiRepository;
    private final AuditLogRepository auditLogRepository;
    private final Clock clock;

    public CutiService(PengajuanCutiRepository cutiRepository,
                       KaryawanRepository karyawanRepository,
                       PresensiRepository presensiRepository,
                       AuditLogRepository auditLogRepository,
                       Clock clock) {
        this.cutiRepository = cutiRepository;
        this.karyawanRepository = karyawanRepository;
        this.presensiRepository = presensiRepository;
        this.auditLogRepository = auditLogRepository;
        this.clock = clock;
    }

    public List<PengajuanCuti> getDaftarPengajuan(Karyawan user) {
        if (user.isAdmin()) {
            return cutiRepository.findAllByOrderByDibuatPadaDesc();
        }
        return cutiRepository.findByKaryawanOrderByDibuatPadaDesc(user);
    }

    @Transactional
    public PengajuanCuti ajukan(Karyawan karyawan, JenisPengajuanCuti jenis,
                                LocalDate mulai, LocalDate selesai, String alasan) {
        if (mulai == null || selesai == null) {
            throw new IllegalArgumentException("Tanggal mulai dan selesai wajib diisi.");
        }
        if (selesai.isBefore(mulai)) {
            throw new IllegalArgumentException("Tanggal selesai tidak boleh sebelum tanggal mulai.");
        }
        if (alasan == null || alasan.trim().length() < 5) {
            throw new IllegalArgumentException("Alasan pengajuan minimal 5 karakter.");
        }

        int jumlahHari = (int) ChronoUnit.DAYS.between(mulai, selesai) + 1;
        if (jenis == JenisPengajuanCuti.CUTI_TAHUNAN && jumlahHari > karyawan.getSisaCuti()) {
            throw new IllegalArgumentException(
                    "Sisa cuti tidak mencukupi (tersisa " + karyawan.getSisaCuti() + " hari, diajukan " + jumlahHari + " hari)."
            );
        }

        PengajuanCuti cuti = new PengajuanCuti();
        cuti.setKaryawan(karyawan);
        cuti.setJenis(jenis);
        cuti.setTanggalMulai(mulai);
        cuti.setTanggalSelesai(selesai);
        cuti.setJumlahHari(jumlahHari);
        cuti.setAlasan(alasan.trim());
        cuti.setStatus(StatusPengajuan.MENUNGGU);
        cuti.setDibuatPada(LocalDateTime.now(clock));

        PengajuanCuti saved = cutiRepository.save(cuti);
        auditLogRepository.save(new AuditLog(
                karyawan.getNama(),
                "AJUKAN_CUTI",
                karyawan.getNama() + " mengajukan " + jenis.getLabel() + " (" + jumlahHari + " hari).",
                LocalDateTime.now(clock),
                karyawan.getId()
        ));
        return saved;
    }

    @Transactional
    public void setujui(Long cutiId, Karyawan admin, String catatanAdmin) {
        PengajuanCuti cuti = cutiRepository.findById(cutiId)
                .orElseThrow(() -> new IllegalArgumentException("Pengajuan tidak ditemukan."));
        if (cuti.getStatus() != StatusPengajuan.MENUNGGU) {
            throw new IllegalStateException("Pengajuan sudah diproses sebelumnya.");
        }

        Karyawan pemohon = cuti.getKaryawan();
        if (cuti.getJenis() == JenisPengajuanCuti.CUTI_TAHUNAN) {
            if (cuti.getJumlahHari() > pemohon.getSisaCuti()) {
                throw new IllegalStateException("Kuota cuti karyawan tidak mencukupi.");
            }
            pemohon.setSisaCuti(pemohon.getSisaCuti() - cuti.getJumlahHari());
            karyawanRepository.save(pemohon);
        }

        cuti.setStatus(StatusPengajuan.DISETUJUI);
        cuti.setDiprosesOleh(admin.getNama());
        cuti.setCatatanAdmin(catatanAdmin != null ? catatanAdmin.trim() : "Disetujui");
        cutiRepository.save(cuti);

        StatusKehadiran statusKehadiran = cuti.getJenis() == JenisPengajuanCuti.CUTI_TAHUNAN
                ? StatusKehadiran.CUTI
                : StatusKehadiran.IZIN;

        LocalDate cursor = cuti.getTanggalMulai();
        while (!cursor.isAfter(cuti.getTanggalSelesai())) {
            LocalDate tanggal = cursor;
            if (presensiRepository.findByKaryawanAndTanggal(pemohon, tanggal).isEmpty()) {
                Presensi p = new Presensi();
                p.setKaryawan(pemohon);
                p.setTanggal(tanggal);
                p.setMetode(TipeMetodePresensi.MANUAL_ADMIN);
                p.setStatus(statusKehadiran);
                p.setMenitTerlambat(0);
                p.setMenitLembur(0);
                p.setLokasiLabel("Persetujuan " + cuti.getJenis().getLabel());
                p.setCatatan(cuti.getAlasan());
                presensiRepository.save(p);
            }
            cursor = cursor.plusDays(1);
        }

        auditLogRepository.save(new AuditLog(
                admin.getNama(),
                "SETUJUI_CUTI",
                admin.getNama() + " menyetujui " + cuti.getJenis().getLabel() + " milik " + pemohon.getNama() + ".",
                LocalDateTime.now(clock),
                pemohon.getId()
        ));
    }

    @Transactional
    public void tolak(Long cutiId, Karyawan admin, String catatanAdmin) {
        PengajuanCuti cuti = cutiRepository.findById(cutiId)
                .orElseThrow(() -> new IllegalArgumentException("Pengajuan tidak ditemukan."));
        if (cuti.getStatus() != StatusPengajuan.MENUNGGU) {
            throw new IllegalStateException("Pengajuan sudah diproses sebelumnya.");
        }

        cuti.setStatus(StatusPengajuan.DITOLAK);
        cuti.setDiprosesOleh(admin.getNama());
        cuti.setCatatanAdmin(catatanAdmin != null && !catatanAdmin.isBlank() ? catatanAdmin.trim() : "Ditolak");
        cutiRepository.save(cuti);

        auditLogRepository.save(new AuditLog(
                admin.getNama(),
                "TOLAK_CUTI",
                admin.getNama() + " menolak " + cuti.getJenis().getLabel() + " milik " + cuti.getKaryawan().getNama() + ".",
                LocalDateTime.now(clock),
                cuti.getKaryawan().getId()
        ));
    }
}
