package com.presensi.controller;

import com.presensi.domain.entity.AuditLog;
import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.repository.AuditLogRepository;
import com.presensi.repository.PengaturanKantorRepository;
import com.presensi.service.PresensiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.LocalDateTime;

@Controller
public class PengaturanController {

    private final PresensiService presensiService;
    private final PengaturanKantorRepository kantorRepository;
    private final AuditLogRepository auditLogRepository;
    private final Clock clock;

    public PengaturanController(PresensiService presensiService,
                                PengaturanKantorRepository kantorRepository,
                                AuditLogRepository auditLogRepository,
                                Clock clock) {
        this.presensiService = presensiService;
        this.kantorRepository = kantorRepository;
        this.auditLogRepository = auditLogRepository;
        this.clock = clock;
    }

    @GetMapping("/pengaturan")
    public String pengaturanPage(Model model) {
        model.addAttribute("kantor", presensiService.getPengaturanKantor());
        model.addAttribute("auditLogs", auditLogRepository.findTop20ByOrderByWaktuDesc());
        return "pengaturan";
    }

    @PostMapping("/pengaturan/kantor")
    public String updateKantor(@ModelAttribute("currentUser") Karyawan currentUser,
                               @RequestParam String namaKantor,
                               @RequestParam String alamat,
                               @RequestParam double latitude,
                               @RequestParam double longitude,
                               @RequestParam int radiusMeter,
                               RedirectAttributes ra) {
        if (radiusMeter < 20 || radiusMeter > 5000) {
            ra.addFlashAttribute("errorMessage", "Radius kantor harus antara 20 hingga 5000 meter.");
            return "redirect:/pengaturan";
        }
        PengaturanKantor kantor = presensiService.getPengaturanKantor();
        kantor.setNamaKantor(namaKantor.trim());
        kantor.setAlamat(alamat.trim());
        kantor.setLatitude(latitude);
        kantor.setLongitude(longitude);
        kantor.setRadiusMeter(radiusMeter);
        kantorRepository.save(kantor);

        auditLogRepository.save(new AuditLog(
                currentUser.getNama(),
                "UBAH_LOKASI",
                currentUser.getNama() + " memperbarui lokasi kantor (" + namaKantor.trim() + ", radius " + radiusMeter + "m).",
                LocalDateTime.now(clock)
        ));
        ra.addFlashAttribute("successMessage", "Pengaturan lokasi kantor berhasil disimpan.");
        return "redirect:/pengaturan";
    }
}
