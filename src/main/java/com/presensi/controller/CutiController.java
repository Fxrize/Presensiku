package com.presensi.controller;

import com.presensi.domain.enums.JenisPengajuanCuti;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.service.CutiService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class CutiController {

    private final CutiService cutiService;

    public CutiController(CutiService cutiService) {
        this.cutiService = cutiService;
    }

    @GetMapping("/cuti")
    public String cutiPage(@ModelAttribute("currentUser") Karyawan currentUser, Model model) {
        model.addAttribute("daftarCuti", cutiService.getDaftarPengajuan(currentUser));
        model.addAttribute("jenisCutiList", JenisPengajuanCuti.values());
        return "cuti";
    }

    @PostMapping("/cuti/ajukan")
    public String ajukanCuti(@ModelAttribute("currentUser") Karyawan currentUser,
                             @RequestParam JenisPengajuanCuti jenis,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggalMulai,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggalSelesai,
                             @RequestParam String alasan,
                             RedirectAttributes ra) {
        try {
            cutiService.ajukan(currentUser, jenis, tanggalMulai, tanggalSelesai, alasan);
            ra.addFlashAttribute("successMessage", "Pengajuan " + jenis.getLabel() + " berhasil dikirim.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cuti";
    }

    @PostMapping("/cuti/{id}/setujui")
    public String setujuiCuti(@PathVariable Long id,
                              @ModelAttribute("currentUser") Karyawan currentUser,
                              @RequestParam(required = false) String catatanAdmin,
                              RedirectAttributes ra) {
        try {
            cutiService.setujui(id, currentUser, catatanAdmin);
            ra.addFlashAttribute("successMessage", "Pengajuan cuti telah disetujui dan disinkronkan ke presensi.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cuti";
    }

    @PostMapping("/cuti/{id}/tolak")
    public String tolakCuti(@PathVariable Long id,
                            @ModelAttribute("currentUser") Karyawan currentUser,
                            @RequestParam(required = false) String catatanAdmin,
                            RedirectAttributes ra) {
        try {
            cutiService.tolak(id, currentUser, catatanAdmin);
            ra.addFlashAttribute("successMessage", "Pengajuan cuti telah ditolak.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cuti";
    }
}
