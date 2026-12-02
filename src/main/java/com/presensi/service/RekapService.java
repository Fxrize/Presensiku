package com.presensi.service;

import com.presensi.domain.entity.Presensi;
import com.presensi.domain.enums.FormatLaporan;
import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.enums.TipeShift;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.domain.karyawan.KaryawanKontrak;
import com.presensi.domain.karyawan.KaryawanMagang;
import com.presensi.domain.karyawan.KaryawanTetap;
import com.presensi.domain.laporan.BarisRekapKaryawan;
import com.presensi.domain.laporan.ReportExporter;
import com.presensi.domain.shift.AturanShift;
import com.presensi.domain.shift.HasilEvaluasiMasuk;
import com.presensi.repository.KaryawanRepository;
import com.presensi.repository.PresensiRepository;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class RekapService {

    private final KaryawanRepository karyawanRepository;
    private final PresensiRepository presensiRepository;
    private final Map<FormatLaporan, ReportExporter> exporterMap;
    private final Map<TipeShift, AturanShift> shiftMap;

    public RekapService(KaryawanRepository karyawanRepository,
                        PresensiRepository presensiRepository,
                        List<ReportExporter> exporters,
                        List<AturanShift> shifts) {
        this.karyawanRepository = karyawanRepository;
        this.presensiRepository = presensiRepository;

        this.exporterMap = new EnumMap<>(FormatLaporan.class);
        for (ReportExporter e : exporters) {
            this.exporterMap.put(e.getFormat(), e);
        }
        this.shiftMap = new EnumMap<>(TipeShift.class);
        for (AturanShift s : shifts) {
            this.shiftMap.put(s.getTipe(), s);
        }
    }

    public List<BarisRekapKaryawan> hitungRekapBulanan(YearMonth bulan) {
        LocalDate start = bulan.atDay(1);
        LocalDate end = bulan.atEndOfMonth();
        List<Karyawan> daftarKaryawan = karyawanRepository.findAllByOrderByIdAsc();
        List<Presensi> semuaLog = presensiRepository.findByTanggalBetweenOrderByTanggalDescWaktuMasukDesc(start, end);

        List<BarisRekapKaryawan> hasil = new ArrayList<>();
        // Pemanggilan polimorfik atas List<Karyawan> tanpa percabangan tipe karyawan
        for (Karyawan k : daftarKaryawan) {
            List<Presensi> logK = semuaLog.stream()
                    .filter(p -> p.getKaryawan().getId().equals(k.getId()))
                    .toList();

            int totalHadir = (int) logK.stream()
                    .filter(p -> p.getStatus() == StatusKehadiran.HADIR || p.getStatus() == StatusKehadiran.TERLAMBAT)
                    .count();
            int totalTerlambat = (int) logK.stream()
                    .filter(p -> p.getStatus() == StatusKehadiran.TERLAMBAT)
                    .count();
            int totalIzinCuti = (int) logK.stream()
                    .filter(p -> p.getStatus() == StatusKehadiran.IZIN || p.getStatus() == StatusKehadiran.CUTI)
                    .count();
            int totalMenitTelat = logK.stream().mapToInt(Presensi::getMenitTerlambat).sum();

            long tunjangan = k.hitungTunjanganKehadiran(totalHadir);
            long potongan = k.hitungPotonganTerlambat(totalMenitTelat);
            long bersih = Math.max(0L, tunjangan - potongan);

            hasil.add(new BarisRekapKaryawan(
                    k.getNip(),
                    k.getNama(),
                    k.getLabelStatusKerja(),
                    k.getDepartemen(),
                    k.getTipeShift().getLabel(),
                    totalHadir,
                    totalTerlambat,
                    totalIzinCuti,
                    totalMenitTelat,
                    tunjangan,
                    potongan,
                    bersih
            ));
        }
        return hasil;
    }

    public ReportExporter getExporter(FormatLaporan format) {
        ReportExporter exporter = exporterMap.get(format);
        if (exporter == null) {
            throw new IllegalArgumentException("Format laporan tidak didukung: " + format);
        }
        return exporter;
    }

    public byte[] exportLaporan(FormatLaporan format, YearMonth bulan) {
        String judulPeriode = bulan.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.of("id", "ID")));
        return getExporter(format).export(judulPeriode, hitungRekapBulanan(bulan));
    }

    public SimulasiTunjanganResult simulasiTunjangan(String kodeTipe, TipeShift tipeShift, int menitTerlambat) {
        Karyawan sample = switch (kodeTipe != null ? kodeTipe.toUpperCase(Locale.ROOT) : "TETAP") {
            case "KONTRAK" -> new KaryawanKontrak();
            case "MAGANG" -> new KaryawanMagang();
            default -> new KaryawanTetap();
        };

        AturanShift shift = shiftMap.getOrDefault(tipeShift, shiftMap.get(TipeShift.REGULER));
        LocalTime baseJam = switch (tipeShift) {
            case MALAM -> LocalTime.of(22, 0);
            case REGULER, FLEKSIBEL -> LocalTime.of(8, 0);
        };
        LocalDateTime waktuMasuk = LocalDate.now().atTime(baseJam).plusMinutes(Math.max(0, menitTerlambat));
        HasilEvaluasiMasuk eval = shift.evaluasiCheckIn(waktuMasuk);

        NumberFormat rp = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        rp.setMaximumFractionDigits(0);

        String potonganText = sample.hitungPotonganTerlambat(menitTerlambat) == 0
                ? "Rp 0 (bebas potongan)"
                : rp.format(sample.hitungPotonganTerlambat(menitTerlambat));

        String wfhText = (sample.bolehWfh() ? "Diizinkan" : "Wajib WFO")
                + " / " + sample.getKuotaCutiTahunan() + " hari per tahun";

        String statusText = eval.status() == StatusKehadiran.HADIR
                ? "Tepat Waktu"
                : "Terlambat (" + eval.menitTerlambat() + " mnt)";

        return new SimulasiTunjanganResult(
                sample.getLabelStatusKerja(),
                shift.getNamaTampilan(),
                sample.getDeskripsiTunjangan(),
                potonganText,
                wfhText,
                statusText
        );
    }
}
