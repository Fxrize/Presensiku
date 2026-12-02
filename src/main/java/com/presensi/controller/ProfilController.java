package com.presensi.controller;

import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.service.KaryawanService;
import com.presensi.service.PresensiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfilController {

    private final KaryawanService karyawanService;
    private final PresensiService presensiService;

    public ProfilController(KaryawanService karyawanService, PresensiService presensiService) {
        this.karyawanService = karyawanService;
        this.presensiService = presensiService;
    }

    @GetMapping("/profil")
    public String profilPage(Model model) {
        PengaturanKantor kantor = presensiService.getPengaturanKantor();
        model.addAttribute("kantor", kantor);
        return "profil";
    }

    @PostMapping("/profil/avatar")
    public String pilihAvatar(@ModelAttribute("currentUser") Karyawan currentUser,
                              @RequestParam String avatarKey,
                              RedirectAttributes ra) {
        try {
            karyawanService.pilihAvatarBawaan(currentUser, avatarKey);
            ra.addFlashAttribute("successMessage", "Avatar profil berhasil diperbarui.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/profil";
    }

    @PostMapping("/profil/upload-foto")
    public String uploadFoto(@ModelAttribute("currentUser") Karyawan currentUser,
                             @RequestParam("foto") MultipartFile foto,
                             RedirectAttributes ra) {
        try {
            karyawanService.uploadFotoProfil(currentUser, foto);
            ra.addFlashAttribute("successMessage", "Foto profil berhasil diunggah.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/profil";
    }

    @PostMapping("/profil/reset-foto")
    public String resetFoto(@ModelAttribute("currentUser") Karyawan currentUser, RedirectAttributes ra) {
        karyawanService.resetFotoProfil(currentUser);
        ra.addFlashAttribute("successMessage", "Avatar profil dikembalikan ke bawaan.");
        return "redirect:/profil";
    }

    @PostMapping("/profil/ubah-password")
    public String ubahPassword(@ModelAttribute("currentUser") Karyawan currentUser,
                               @RequestParam String passwordLama,
                               @RequestParam String passwordBaru,
                               RedirectAttributes ra) {
        try {
            karyawanService.ubahPassword(currentUser, passwordLama, passwordBaru);
            ra.addFlashAttribute("successMessage", "Kata sandi berhasil diperbarui.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/profil";
    }
}
