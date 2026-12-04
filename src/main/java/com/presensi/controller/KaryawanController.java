package com.presensi.controller;

import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.StatusKehadiran;
import com.presensi.domain.enums.TipeShift;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.service.KaryawanService;
import com.presensi.service.PresensiService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
public class KaryawanController {

    private final KaryawanService karyawanService;
    private final PresensiService presensiService;
    private final Clock clock;

    public KaryawanController(KaryawanService karyawanService,
                              PresensiService presensiService,
                              Clock clock) {
        this.karyawanService = karyawanService;
        this.presensiService = presensiService;
        this.clock = clock;
    }

    @GetMapping("/karyawan")
    public String karyawanPage(@RequestParam(required = false) String q,
                               @RequestParam(required = false) String tipe,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
                               @RequestParam(required = false) String statusFilter,
                               Model model) {
        LocalDate tglLog = tanggal != null ? tanggal : LocalDate.now(clock);

        model.addAttribute("daftarKaryawan", karyawanService.findAllFiltered(q, tipe));
        model.addAttribute("q", q != null ? q : "");
        model.addAttribute("tipeFilter", tipe != null ? tipe : "");
        model.addAttribute("tanggalLog", tglLog);
        model.addAttribute("statusFilter", statusFilter != null ? statusFilter : "");
        model.addAttribute("logPresensi", presensiService.getLogPresensiByTanggal(tglLog, tipe, statusFilter));
        model.addAttribute("shiftList", TipeShift.values());
        model.addAttribute("roleList", RolePengguna.values());
        model.addAttribute("statusKehadiranList", StatusKehadiran.values());
        return "karyawan";
    }

    @PostMapping("/karyawan/tambah")
    public String tambahKaryawan(@ModelAttribute(name = "currentUser", binding = false) Karyawan currentUser,
                                 @RequestParam String tipeKaryawan,
                                 @RequestParam String nip,
                                 @RequestParam String nama,
                                 @RequestParam String email,
                                 @RequestParam String departemen,
                                 @RequestParam String jabatan,
                                 @RequestParam TipeShift tipeShift,
                                 @RequestParam RolePengguna role,
                                 @RequestParam(required = false) String password,
                                 RedirectAttributes ra) {
        try {
            karyawanService.tambahKaryawan(tipeKaryawan, nip, nama, email, departemen, jabatan, tipeShift, role, password, currentUser);
            ra.addFlashAttribute("successMessage", "Karyawan " + nama + " berhasil ditambahkan.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/karyawan";
    }

    @PostMapping("/karyawan/{id}/toggle-aktif")
    public String toggleAktif(@PathVariable Long id,
                              @ModelAttribute(name = "currentUser", binding = false) Karyawan currentUser,
                              RedirectAttributes ra) {
        try {
            karyawanService.toggleAktif(id, currentUser);
            ra.addFlashAttribute("successMessage", "Status akun karyawan diperbarui.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/karyawan";
    }

    @PostMapping("/karyawan/koreksi-presensi")
    public String koreksiPresensi(@ModelAttribute(name = "currentUser", binding = false) Karyawan currentUser,
                                  @RequestParam Long karyawanId,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime jamMasuk,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime jamPulang,
                                  @RequestParam StatusKehadiran status,
                                  @RequestParam String alasan,
                                  RedirectAttributes ra) {
        try {
            LocalDateTime in = tanggal.atTime(jamMasuk);
            LocalDateTime out = jamPulang != null ? tanggal.atTime(jamPulang) : null;
            presensiService.koreksiAdmin(currentUser, karyawanId, tanggal, in, out, status, alasan);
            ra.addFlashAttribute("successMessage", "Koreksi presensi berhasil disimpan.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/karyawan";
    }
}
