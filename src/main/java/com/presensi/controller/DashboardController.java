package com.presensi.controller;

import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.service.PresensiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Clock;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

@Controller
public class DashboardController {

    private final PresensiService presensiService;
    private final Clock clock;

    public DashboardController(PresensiService presensiService, Clock clock) {
        this.presensiService = presensiService;
        this.clock = clock;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String bulan,
                            @RequestParam(required = false) String periode,
                            @RequestParam(required = false) String q,
                            @ModelAttribute("currentUser") Karyawan currentUser,
                            Model model) {
        YearMonth bulanKalender = parseYearMonth(bulan);
        YearMonth bulanTop = parseYearMonth(periode);
        YearMonth bulanSekarang = YearMonth.now(clock);

        model.addAttribute("izinCutiCount", presensiService.countIzinCutiHariIni());
        model.addAttribute("totalKaryawan", presensiService.countTotalKaryawanAktif());
        model.addAttribute("terlambatCount", presensiService.countStatusHariIni(StatusKehadiran.TERLAMBAT));
        model.addAttribute("hadirCount", presensiService.countStatusHariIni(StatusKehadiran.HADIR));

        model.addAttribute("bulanKalender", bulanKalender.toString());
        model.addAttribute("bulanKalenderLabel", formatBulan(bulanKalender));
        model.addAttribute("prevBulan", bulanKalender.minusMonths(1).toString());
        model.addAttribute("nextBulan", bulanKalender.plusMonths(1).toString());
        model.addAttribute("leadingBlanks", presensiService.getLeadingCalendarBlanks(bulanKalender));
        Karyawan fokus = (currentUser != null && !currentUser.isAdmin()) ? currentUser : null;
        model.addAttribute("calendarDays", presensiService.getKalenderBulan(bulanKalender, fokus));

        model.addAttribute("aktivitasList", presensiService.getAktivitasTerbaru(q));
        model.addAttribute("searchQuery", q != null ? q : "");

        Map<String, Integer> pctMap = presensiService.getPersentaseKehadiranPerTipe(bulanSekarang);
        model.addAttribute("pctTetap", pctMap.getOrDefault("TETAP", 0));
        model.addAttribute("pctKontrak", pctMap.getOrDefault("KONTRAK", 0));
        model.addAttribute("pctMagang", pctMap.getOrDefault("MAGANG", 0));

        model.addAttribute("periodeTop", bulanTop.toString());
        model.addAttribute("periodeSekarang", bulanSekarang.toString());
        model.addAttribute("periodeSekarangLabel", formatBulan(bulanSekarang));
        model.addAttribute("periodeLalu", bulanSekarang.minusMonths(1).toString());
        model.addAttribute("periodeLaluLabel", formatBulan(bulanSekarang.minusMonths(1)));
        model.addAttribute("topDisiplinList", presensiService.getTopDisiplin(bulanTop));

        return "dashboard";
    }

    private YearMonth parseYearMonth(String raw) {
        if (raw == null || raw.isBlank()) {
            return YearMonth.now(clock);
        }
        try {
            return YearMonth.parse(raw.trim());
        } catch (Exception ignored) {
            return YearMonth.now(clock);
        }
    }

    private String formatBulan(YearMonth ym) {
        return ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.of("id", "ID")));
    }
}
