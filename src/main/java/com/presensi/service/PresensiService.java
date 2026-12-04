package com.presensi.service;

import com.presensi.domain.entity.AuditLog;
import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.entity.Presensi;
import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.enums.TipeShift;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.domain.metode.HasilVerifikasi;
import com.presensi.domain.metode.MetodePresensi;
import com.presensi.domain.metode.PermintaanPresensi;
import com.presensi.domain.shift.AturanShift;
import com.presensi.domain.shift.HasilEvaluasiMasuk;
import com.presensi.repository.AuditLogRepository;
import com.presensi.repository.KaryawanRepository;
import com.presensi.repository.PengaturanKantorRepository;
import com.presensi.repository.PresensiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class PresensiService {

    private static final DateTimeFormatter JAM_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final PresensiRepository presensiRepository;
    private final KaryawanRepository karyawanRepository;
    private final PengaturanKantorRepository kantorRepository;
    private final AuditLogRepository auditLogRepository;
    private final Map<TipeMetodePresensi, MetodePresensi> metodeMap;
    private final Map<TipeShift, AturanShift> shiftMap;
    private final Clock clock;

    public PresensiService(PresensiRepository presensiRepository,
                           KaryawanRepository karyawanRepository,
                           PengaturanKantorRepository kantorRepository,
                           AuditLogRepository auditLogRepository,
                           List<MetodePresensi> metodeList,
                           List<AturanShift> shiftList,
                           Clock clock) {
        this.presensiRepository = presensiRepository;
        this.karyawanRepository = karyawanRepository;
        this.kantorRepository = kantorRepository;
        this.auditLogRepository = auditLogRepository;
        this.clock = clock;

        this.metodeMap = new EnumMap<>(TipeMetodePresensi.class);
        for (MetodePresensi m : metodeList) {
            this.metodeMap.put(m.getTipe(), m);
        }
        this.shiftMap = new EnumMap<>(TipeShift.class);
        for (AturanShift s : shiftList) {
            this.shiftMap.put(s.getTipe(), s);
        }
    }

    public PengaturanKantor getPengaturanKantor() {
        return kantorRepository.findAll().stream().findFirst()
                .orElseGet(() -> kantorRepository.save(
                        new PengaturanKantor(
                                "Universitas Muhammadiyah Purwokerto",
                                "Jl. KH. Ahmad Dahlan, Dukuhwaluh, Kembaran, Banyumas, Jawa Tengah",
                                -7.413761,
                                109.272970,
                                200
                        )
                ));
    }

    public Optional<Presensi> getPresensiHariIni(Karyawan karyawan) {
        return presensiRepository.findByKaryawanAndTanggal(karyawan, LocalDate.now(clock));
    }

    public List<Presensi> getRiwayatSaya(Karyawan karyawan) {
        return presensiRepository.findTop15ByKaryawanOrderByTanggalDesc(karyawan);
    }

    @Transactional
    public Presensi checkIn(Karyawan karyawan, TipeMetodePresensi tipeMetode, PermintaanPresensi req) {
        LocalDate hariIni = LocalDate.now(clock);
        if (presensiRepository.findByKaryawanAndTanggal(karyawan, hariIni).isPresent()) {
            throw new IllegalStateException("Anda sudah melakukan presensi hari ini.");
        }

        MetodePresensi strategiMetode = metodeMap.get(tipeMetode);
        if (strategiMetode == null) {
            throw new IllegalArgumentException("Metode presensi tidak dikenali.");
        }

        PengaturanKantor kantor = getPengaturanKantor();
        HasilVerifikasi verifikasi = strategiMetode.verifikasi(req, karyawan, kantor);
        if (!verifikasi.valid()) {
            throw new IllegalArgumentException(verifikasi.pesan());
        }

        LocalDateTime sekarang = LocalDateTime.now(clock);
        AturanShift aturanShift = shiftMap.get(karyawan.getTipeShift());
        HasilEvaluasiMasuk evaluasi = aturanShift.evaluasiCheckIn(sekarang);

        Presensi p = new Presensi();
        p.setKaryawan(karyawan);
        p.setTanggal(hariIni);
        p.setWaktuMasuk(sekarang);
        p.setMetode(tipeMetode);
        p.setStatus(evaluasi.status());
        p.setMenitTerlambat(evaluasi.menitTerlambat());
        p.setMenitLembur(0);
        p.setJarakMeter(verifikasi.jarakMeter());
        p.setLokasiLabel(verifikasi.lokasiLabel());
        p.setCatatan(req.catatan() != null ? req.catatan().trim() : null);

        Presensi saved = presensiRepository.save(p);
        auditLogRepository.save(new AuditLog(
                karyawan.getNama(),
                "CHECK_IN",
                karyawan.getNama() + " Check-In " + tipeMetode.getLabel() + " pukul " + sekarang.format(JAM_FMT)
                        + " (" + evaluasi.status().getLabel() + ").",
                sekarang,
                karyawan.getId()
        ));
        return saved;
    }

    @Transactional
    public Presensi checkOut(Karyawan karyawan) {
        LocalDate hariIni = LocalDate.now(clock);
        Presensi p = presensiRepository.findByKaryawanAndTanggal(karyawan, hariIni)
                .orElseThrow(() -> new IllegalStateException("Anda belum melakukan Check-In hari ini."));
        if (p.getWaktuPulang() != null) {
            throw new IllegalStateException("Anda sudah melakukan Check-Out hari ini.");
        }

        LocalDateTime sekarang = LocalDateTime.now(clock);
        AturanShift aturanShift = shiftMap.get(karyawan.getTipeShift());
        int lembur = aturanShift.hitungMenitLembur(p.getWaktuMasuk(), sekarang);
        p.setWaktuPulang(sekarang);
        p.setMenitLembur(lembur);

        Presensi saved = presensiRepository.save(p);
        auditLogRepository.save(new AuditLog(
                karyawan.getNama(),
                "CHECK_OUT",
                karyawan.getNama() + " Check-Out pukul " + sekarang.format(JAM_FMT)
                        + (lembur > 0 ? " (lembur " + lembur + " menit)." : "."),
                sekarang,
                karyawan.getId()
        ));
        return saved;
    }

    @Transactional
    public Presensi koreksiAdmin(Karyawan admin, Long karyawanId, LocalDate tanggal,
                                 LocalDateTime waktuMasuk, LocalDateTime waktuPulang,
                                 StatusKehadiran status, String alasan) {
        Karyawan target = karyawanRepository.findById(karyawanId)
                .orElseThrow(() -> new IllegalArgumentException("Karyawan tidak ditemukan."));
        PengaturanKantor kantor = getPengaturanKantor();
        MetodePresensi koreksi = metodeMap.get(TipeMetodePresensi.MANUAL_ADMIN);
        HasilVerifikasi verifikasi = koreksi.verifikasi(
                new PermintaanPresensi(null, null, null, alasan, alasan),
                target,
                kantor
        );
        if (!verifikasi.valid()) {
            throw new IllegalArgumentException(verifikasi.pesan());
        }

        Presensi p = presensiRepository.findByKaryawanAndTanggal(target, tanggal)
                .orElseGet(Presensi::new);
        p.setKaryawan(target);
        p.setTanggal(tanggal);
        p.setWaktuMasuk(waktuMasuk);
        p.setWaktuPulang(waktuPulang);
        p.setMetode(TipeMetodePresensi.MANUAL_ADMIN);
        p.setStatus(status);
        p.setLokasiLabel(verifikasi.lokasiLabel());
        p.setCatatan(alasan.trim());
        if (status == StatusKehadiran.HADIR) {
            p.setMenitTerlambat(0);
        }

        Presensi saved = presensiRepository.save(p);
        auditLogRepository.save(new AuditLog(
                admin.getNama(),
                "KOREKSI_ADMIN",
                admin.getNama() + " mengoreksi presensi " + target.getNama() + " (" + tanggal + "): " + alasan.trim(),
                LocalDateTime.now(clock),
                target.getId()
        ));
        return saved;
    }

    public long countTotalKaryawanAktif() {
        return karyawanRepository.findByAktifTrueOrderByNamaAsc().size();
    }

    public long countStatusHariIni(StatusKehadiran status) {
        return presensiRepository.findByTanggalOrderByWaktuMasukDesc(LocalDate.now(clock)).stream()
                .filter(p -> p.getStatus() == status)
                .count();
    }

    public long countIzinCutiHariIni() {
        return presensiRepository.findByTanggalOrderByWaktuMasukDesc(LocalDate.now(clock)).stream()
                .filter(p -> p.getStatus() == StatusKehadiran.IZIN || p.getStatus() == StatusKehadiran.CUTI)
                .count();
    }

    public List<Presensi> getAktivitasTerbaru(String query) {
        List<Presensi> list = presensiRepository.findTop15ByOrderByTanggalDescWaktuMasukDesc();
        if (query == null || query.isBlank()) {
            return list;
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        return list.stream()
                .filter(p -> p.getKaryawan().getNama().toLowerCase(Locale.ROOT).contains(q)
                        || p.getKaryawan().getLabelStatusKerja().toLowerCase(Locale.ROOT).contains(q)
                        || p.getMetode().getLabel().toLowerCase(Locale.ROOT).contains(q)
                        || p.getStatus().getLabel().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    public int getLeadingCalendarBlanks(YearMonth bulan) {
        DayOfWeek dow = bulan.atDay(1).getDayOfWeek();
        return dow.getValue() - 1; // Senin = 0, Minggu = 6
    }

    public List<CalendarDayDto> getKalenderBulan(YearMonth bulan, Karyawan fokusKaryawan) {
        LocalDate start = bulan.atDay(1);
        LocalDate end = bulan.atEndOfMonth();
        List<Presensi> logs = fokusKaryawan != null
                ? presensiRepository.findByKaryawanAndTanggalBetweenOrderByTanggalDesc(fokusKaryawan, start, end)
                : presensiRepository.findByTanggalBetweenOrderByTanggalDescWaktuMasukDesc(start, end);

        List<CalendarDayDto> days = new ArrayList<>();
        for (int d = 1; d <= bulan.lengthOfMonth(); d++) {
            LocalDate date = bulan.atDay(d);
            List<Presensi> dayLogs = logs.stream().filter(p -> p.getTanggal().equals(date)).toList();

            String code = "NONE";
            String detail = "Tidak ada catatan presensi pada tanggal ini.";
            if (!dayLogs.isEmpty()) {
                boolean adaHadir = dayLogs.stream().anyMatch(p -> p.getStatus() == StatusKehadiran.HADIR);
                boolean adaTelat = dayLogs.stream().anyMatch(p -> p.getStatus() == StatusKehadiran.TERLAMBAT);
                boolean adaCuti = dayLogs.stream().anyMatch(p -> p.getStatus() == StatusKehadiran.CUTI || p.getStatus() == StatusKehadiran.IZIN);

                if (adaHadir && !adaTelat) {
                    code = "HADIR";
                } else if (adaTelat) {
                    code = "TERLAMBAT";
                } else if (adaCuti) {
                    code = "CUTI";
                }

                long jmlHadir = dayLogs.stream().filter(p -> p.getStatus() == StatusKehadiran.HADIR).count();
                long jmlTelat = dayLogs.stream().filter(p -> p.getStatus() == StatusKehadiran.TERLAMBAT).count();
                long jmlCuti = dayLogs.stream().filter(p -> p.getStatus() == StatusKehadiran.CUTI || p.getStatus() == StatusKehadiran.IZIN).count();
                detail = "Hadir: " + jmlHadir + ", Terlambat: " + jmlTelat + ", Izin/Cuti: " + jmlCuti + ".";
            }
            days.add(new CalendarDayDto(d, date, code, detail));
        }
        return days;
    }

    public Map<String, Integer> getPersentaseKehadiranPerTipe(YearMonth bulan) {
        LocalDate start = bulan.atDay(1);
        LocalDate end = bulan.atEndOfMonth();
        List<Presensi> logs = presensiRepository.findByTanggalBetweenOrderByTanggalDescWaktuMasukDesc(start, end);
        List<Karyawan> aktif = karyawanRepository.findByAktifTrueOrderByNamaAsc();

        Map<String, Integer> result = new java.util.LinkedHashMap<>();
        for (String kode : List.of("TETAP", "KONTRAK", "MAGANG")) {
            List<Karyawan> group = aktif.stream().filter(k -> k.getKodeTipe().equals(kode)).toList();
            if (group.isEmpty()) {
                result.put(kode, 0);
                continue;
            }
            List<Presensi> groupLogs = logs.stream()
                    .filter(p -> p.getKaryawan().getKodeTipe().equals(kode))
                    .toList();
            if (groupLogs.isEmpty()) {
                result.put(kode, 0);
                continue;
            }
            long onTimeOrHadir = groupLogs.stream()
                    .filter(p -> p.getStatus() == StatusKehadiran.HADIR)
                    .count();
            int pct = (int) Math.round((onTimeOrHadir * 100.0) / groupLogs.size());
            result.put(kode, Math.min(100, Math.max(0, pct)));
        }
        return result;
    }

    public List<TopDisiplinDto> getTopDisiplin(YearMonth bulan) {
        LocalDate start = bulan.atDay(1);
        LocalDate end = bulan.atEndOfMonth();
        List<Presensi> logs = presensiRepository.findByTanggalBetweenOrderByTanggalDescWaktuMasukDesc(start, end);
        List<Karyawan> semua = karyawanRepository.findByAktifTrueOrderByNamaAsc();

        record ScoreHolder(Karyawan k, double score) {}
        List<ScoreHolder> ranked = new ArrayList<>();
        for (Karyawan k : semua) {
            List<Presensi> kLogs = logs.stream().filter(p -> p.getKaryawan().getId().equals(k.getId())).toList();
            if (kLogs.isEmpty()) {
                continue;
            }
            long hadir = kLogs.stream().filter(p -> p.getStatus() == StatusKehadiran.HADIR).count();
            long telat = kLogs.stream().filter(p -> p.getStatus() == StatusKehadiran.TERLAMBAT).count();
            double pct = ((hadir * 1.0 + telat * 0.7) / kLogs.size()) * 100.0;
            ranked.add(new ScoreHolder(k, Math.min(100.0, pct)));
        }

        ranked.sort(Comparator.comparingDouble(ScoreHolder::score).reversed());
        String[] rankLabels = {"1st", "2nd", "3rd"};
        List<TopDisiplinDto> top = new ArrayList<>();
        for (int i = 0; i < Math.min(3, ranked.size()); i++) {
            Karyawan k = ranked.get(i).k();
            String cardBg = k.getWarnaStatus();
            boolean isGold = "MAGANG".equals(k.getKodeTipe());
            String cardFg = isGold ? "#1E1B4B" : "#FFFFFF";
            String pillBg = isGold ? "#FDE047" : "rgba(255,255,255,0.22)";
            String pillFg = isGold ? "#1E1B4B" : "#FFFFFF";
            String scoreTxt = String.format(Locale.US, "%.1f%%", ranked.get(i).score());

            top.add(new TopDisiplinDto(
                    k.getNama(),
                    k.getLabelStatusKerja(),
                    k.getKodeTipe(),
                    k.getAvatarKey(),
                    k.getFotoProfilPath(),
                    scoreTxt,
                    rankLabels[i],
                    cardBg,
                    cardFg,
                    pillBg,
                    pillFg
            ));
        }
        return top;
    }

    public List<Presensi> getLogPresensiByTanggal(LocalDate tanggal, String tipeFilter, String statusFilter) {
        return presensiRepository.findByTanggalOrderByWaktuMasukDesc(tanggal).stream()
                .filter(p -> tipeFilter == null || tipeFilter.isBlank() || p.getKaryawan().getKodeTipe().equalsIgnoreCase(tipeFilter))
                .filter(p -> statusFilter == null || statusFilter.isBlank() || p.getStatus().name().equalsIgnoreCase(statusFilter))
                .toList();
    }
}
