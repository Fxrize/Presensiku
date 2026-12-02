package com.presensi.controller;

import com.presensi.domain.enums.FormatLaporan;
import com.presensi.domain.enums.TipeShift;
import com.presensi.domain.laporan.ReportExporter;
import com.presensi.service.RekapService;
import com.presensi.service.SimulasiTunjanganResult;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Clock;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Controller
public class RekapController {

    private final RekapService rekapService;
    private final Clock clock;

    public RekapController(RekapService rekapService, Clock clock) {
        this.rekapService = rekapService;
        this.clock = clock;
    }

    @GetMapping("/rekap")
    public String rekapPage(@RequestParam(required = false) String bulan, Model model) {
        YearMonth ym = parseYearMonth(bulan);
        model.addAttribute("bulan", ym.toString());
        model.addAttribute("bulanLabel", ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.of("id", "ID"))));
        model.addAttribute("rekapList", rekapService.hitungRekapBulanan(ym));
        model.addAttribute("shiftList", TipeShift.values());
        model.addAttribute("simulasiAwal", rekapService.simulasiTunjangan("TETAP", TipeShift.REGULER, 15));
        return "rekap";
    }

    @GetMapping("/rekap/export")
    public ResponseEntity<byte[]> exportLaporan(@RequestParam FormatLaporan format,
                                                @RequestParam(required = false) String bulan) {
        YearMonth ym = parseYearMonth(bulan);
        ReportExporter exporter = rekapService.getExporter(format);
        byte[] bytes = rekapService.exportLaporan(format, ym);

        String filename = "rekap-presensi-" + ym + "." + exporter.getFileExtension();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(exporter.getContentType()))
                .body(bytes);
    }

    @GetMapping("/api/simulasi-tunjangan")
    @ResponseBody
    public SimulasiTunjanganResult simulasiTunjangan(@RequestParam(defaultValue = "TETAP") String tipe,
                                                     @RequestParam(defaultValue = "REGULER") TipeShift shift,
                                                     @RequestParam(defaultValue = "15") int menit) {
        return rekapService.simulasiTunjangan(tipe, shift, menit);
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
}
