package com.presensi.config;

import com.presensi.domain.entity.AuditLog;
import com.presensi.domain.entity.PengajuanCuti;
import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.entity.Presensi;
import com.presensi.domain.enums.JenisPengajuanCuti;
import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.enums.StatusPengajuan;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.enums.TipeShift;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.domain.karyawan.KaryawanKontrak;
import com.presensi.domain.karyawan.KaryawanMagang;
import com.presensi.domain.karyawan.KaryawanTetap;
import com.presensi.repository.AuditLogRepository;
import com.presensi.repository.KaryawanRepository;
import com.presensi.repository.PengajuanCutiRepository;
import com.presensi.repository.PengaturanKantorRepository;
import com.presensi.repository.PresensiRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final KaryawanRepository karyawanRepository;
    private final PresensiRepository presensiRepository;
    private final PengajuanCutiRepository cutiRepository;
    private final PengaturanKantorRepository kantorRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public DataSeeder(KaryawanRepository karyawanRepository,
                      PresensiRepository presensiRepository,
                      PengajuanCutiRepository cutiRepository,
                      PengaturanKantorRepository kantorRepository,
                      AuditLogRepository auditLogRepository,
                      PasswordEncoder passwordEncoder,
                      Clock clock) {
        this.karyawanRepository = karyawanRepository;
        this.presensiRepository = presensiRepository;
        this.cutiRepository = cutiRepository;
        this.kantorRepository = kantorRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (kantorRepository.count() == 0) {
            kantorRepository.save(new PengaturanKantor(
                    "Kantor Pusat Jakarta",
                    "Jl. Jenderal Sudirman Kav. 52, Jakarta Selatan",
                    -6.2246,
                    106.8095,
                    100
            ));
        }

        if (karyawanRepository.count() > 0) {
            return;
        }

        String passHash = passwordEncoder.encode("password123");

        Karyawan admin = karyawanRepository.save(new KaryawanTetap(
                "EMP-001", "Raka Pratama (Admin HR)", "admin@presensi.id", passHash,
                "Human Resources", "HR Manager", RolePengguna.ROLE_ADMIN, TipeShift.REGULER, "hr"
        ));
        Karyawan tetap1 = karyawanRepository.save(new KaryawanTetap(
                "EMP-002", "Alya Rahma", "tetap@presensi.id", passHash,
                "Engineering", "Senior Software Engineer", RolePengguna.ROLE_KARYAWAN, TipeShift.REGULER, "k1"
        ));
        Karyawan tetap2 = karyawanRepository.save(new KaryawanTetap(
                "EMP-003", "Bima Santoso", "bima@presensi.id", passHash,
                "Operations", "Shift Lead", RolePengguna.ROLE_KARYAWAN, TipeShift.MALAM, "k1"
        ));
        Karyawan kontrak1 = karyawanRepository.save(new KaryawanKontrak(
                "EMP-004", "Dimas Nugraha", "kontrak@presensi.id", passHash,
                "Product Design", "UI/UX Designer", RolePengguna.ROLE_KARYAWAN, TipeShift.FLEKSIBEL, "k2"
        ));
        Karyawan kontrak2 = karyawanRepository.save(new KaryawanKontrak(
                "EMP-005", "Nadia Kusuma", "nadia@presensi.id", passHash,
                "Finance", "Payroll Specialist", RolePengguna.ROLE_KARYAWAN, TipeShift.REGULER, "k2"
        ));
        Karyawan magang1 = karyawanRepository.save(new KaryawanMagang(
                "EMP-006", "Rafi Mahendra", "magang@presensi.id", passHash,
                "Engineering", "Backend Intern", RolePengguna.ROLE_KARYAWAN, TipeShift.REGULER, "k3"
        ));

        List<Karyawan> staf = List.of(admin, tetap1, tetap2, kontrak1, kontrak2, magang1);
        LocalDate hariIni = LocalDate.now(clock);

        // Seed 22 hari kerja ke belakang agar kalender, grafik, dan top disiplin langsung terisi data nyata
        for (int offset = 25; offset >= 1; offset--) {
            LocalDate tgl = hariIni.minusDays(offset);
            if (tgl.getDayOfWeek() == DayOfWeek.SATURDAY || tgl.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }
            for (int idx = 0; idx < staf.size(); idx++) {
                Karyawan k = staf.get(idx);
                // Variasi realistis: kontrak1 sesekali telat, magang1 sesekali telat ringan, tetap1 sangat disiplin
                boolean telat = (idx == 3 && offset % 4 == 0)
                        || (idx == 5 && offset % 5 == 0)
                        || (idx == 4 && offset % 6 == 0);
                boolean izin = (idx == 2 && offset == 5);

                Presensi p = new Presensi();
                p.setKaryawan(k);
                p.setTanggal(tgl);

                if (izin) {
                    p.setMetode(TipeMetodePresensi.MANUAL_ADMIN);
                    p.setStatus(StatusKehadiran.IZIN);
                    p.setMenitTerlambat(0);
                    p.setMenitLembur(0);
                    p.setLokasiLabel("Persetujuan Izin");
                    p.setCatatan("Izin keperluan keluarga");
                } else {
                    int jamMasuk = k.getTipeShift() == TipeShift.MALAM ? 21 : 7;
                    int mntMasuk = telat ? 22 : (50 + idx);
                    if (k.getTipeShift() == TipeShift.MALAM) {
                        jamMasuk = telat ? 22 : 21;
                        mntMasuk = telat ? 25 : 52;
                    } else if (telat) {
                        jamMasuk = 8;
                        mntMasuk = 18 + idx;
                    }
                    LocalDateTime inTime = tgl.atTime(jamMasuk, Math.min(59, mntMasuk));
                    LocalDateTime outTime = k.getTipeShift() == TipeShift.MALAM
                            ? tgl.plusDays(1).atTime(6, 15)
                            : tgl.atTime(17, 5 + idx);

                    TipeMetodePresensi metode = switch ((offset + idx) % 3) {
                        case 0 -> TipeMetodePresensi.GPS;
                        case 1 -> TipeMetodePresensi.QR;
                        default -> k.bolehWfh() ? TipeMetodePresensi.WFH : TipeMetodePresensi.GPS;
                    };

                    p.setWaktuMasuk(inTime);
                    p.setWaktuPulang(outTime);
                    p.setMetode(metode);
                    p.setStatus(telat && k.getTipeShift() != TipeShift.FLEKSIBEL ? StatusKehadiran.TERLAMBAT : StatusKehadiran.HADIR);
                    p.setMenitTerlambat(telat && k.getTipeShift() != TipeShift.FLEKSIBEL ? (18 + idx) : 0);
                    p.setMenitLembur(5 + idx);
                    p.setJarakMeter(metode == TipeMetodePresensi.GPS ? 28 + (idx * 7) : null);
                    p.setLokasiLabel(metode == TipeMetodePresensi.WFH ? "Lokasi Jarak Jauh (WFH)" : "Kantor Pusat Jakarta");
                    p.setCatatan(metode == TipeMetodePresensi.WFH ? "Menyelesaikan sprint modul laporan" : null);
                }
                presensiRepository.save(p);
            }
        }

        // Seed beberapa presensi hari ini (kecuali tetap1/admin agar user bisa langsung mencoba tombol Check-In!)
        Presensi pKontrak1 = new Presensi();
        pKontrak1.setKaryawan(kontrak1);
        pKontrak1.setTanggal(hariIni);
        pKontrak1.setWaktuMasuk(hariIni.atTime(8, 2));
        pKontrak1.setMetode(TipeMetodePresensi.WFH);
        pKontrak1.setStatus(StatusKehadiran.HADIR);
        pKontrak1.setMenitTerlambat(0);
        pKontrak1.setLokasiLabel("Lokasi Jarak Jauh (WFH)");
        pKontrak1.setCatatan("Review komponen antarmuka dashboard");
        presensiRepository.save(pKontrak1);

        Presensi pKontrak2 = new Presensi();
        pKontrak2.setKaryawan(kontrak2);
        pKontrak2.setTanggal(hariIni);
        pKontrak2.setWaktuMasuk(hariIni.atTime(8, 17));
        pKontrak2.setMetode(TipeMetodePresensi.QR);
        pKontrak2.setStatus(StatusKehadiran.TERLAMBAT);
        pKontrak2.setMenitTerlambat(17);
        pKontrak2.setLokasiLabel("Kantor Pusat Jakarta (QR)");
        presensiRepository.save(pKontrak2);

        Presensi pMagang1 = new Presensi();
        pMagang1.setKaryawan(magang1);
        pMagang1.setTanggal(hariIni);
        pMagang1.setWaktuMasuk(hariIni.atTime(7, 52));
        pMagang1.setMetode(TipeMetodePresensi.GPS);
        pMagang1.setStatus(StatusKehadiran.HADIR);
        pMagang1.setMenitTerlambat(0);
        pMagang1.setJarakMeter(34);
        pMagang1.setLokasiLabel("Kantor Pusat Jakarta (34m)");
        presensiRepository.save(pMagang1);

        // Seed pengajuan cuti menunggu persetujuan
        PengajuanCuti cuti1 = new PengajuanCuti();
        cuti1.setKaryawan(kontrak1);
        cuti1.setJenis(JenisPengajuanCuti.CUTI_TAHUNAN);
        cuti1.setTanggalMulai(hariIni.plusDays(4));
        cuti1.setTanggalSelesai(hariIni.plusDays(5));
        cuti1.setJumlahHari(2);
        cuti1.setAlasan("Acara keluarga di luar kota");
        cuti1.setStatus(StatusPengajuan.MENUNGGU);
        cuti1.setDibuatPada(LocalDateTime.now(clock).minusHours(3));
        cutiRepository.save(cuti1);

        PengajuanCuti cuti2 = new PengajuanCuti();
        cuti2.setKaryawan(tetap2);
        cuti2.setJenis(JenisPengajuanCuti.IZIN);
        cuti2.setTanggalMulai(hariIni.plusDays(2));
        cuti2.setTanggalSelesai(hariIni.plusDays(2));
        cuti2.setJumlahHari(1);
        cuti2.setAlasan("Pemeriksaan kesehatan berkala");
        cuti2.setStatus(StatusPengajuan.MENUNGGU);
        cuti2.setDibuatPada(LocalDateTime.now(clock).minusHours(1));
        cutiRepository.save(cuti2);

        auditLogRepository.save(new AuditLog(
                "Dimas Nugraha",
                "CHECK_IN",
                "Dimas Nugraha Check-In WFH pukul 08:02 (Hadir).",
                LocalDateTime.now(clock).minusMinutes(45)
        ));
        auditLogRepository.save(new AuditLog(
                "Nadia Kusuma",
                "CHECK_IN",
                "Nadia Kusuma Check-In Kode QR pukul 08:17 (Terlambat).",
                LocalDateTime.now(clock).minusMinutes(30)
        ));
        auditLogRepository.save(new AuditLog(
                "Rafi Mahendra",
                "CHECK_IN",
                "Rafi Mahendra Check-In Lokasi GPS pukul 07:52 (Hadir).",
                LocalDateTime.now(clock).minusMinutes(20)
        ));
    }
}
