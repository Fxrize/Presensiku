package com.presensi.controller;

import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.enums.TipeMetodePresensi;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.domain.metode.PermintaanPresensi;
import com.presensi.domain.metode.QrTokenService;
import com.presensi.service.PresensiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
public class PresensiController {

    public record QrInfoDto(String token, int sisaDetik, String qrImageBase64) {
    }

    public record QrDecodeResponse(boolean found, String code, String message) {
    }

    private final PresensiService presensiService;
    private final QrTokenService qrTokenService;

    public PresensiController(PresensiService presensiService, QrTokenService qrTokenService) {
        this.presensiService = presensiService;
        this.qrTokenService = qrTokenService;
    }

    @GetMapping("/presensi")
    public String presensiPage(@ModelAttribute("currentUser") Karyawan currentUser, Model model) {
        PengaturanKantor kantor = presensiService.getPengaturanKantor();
        model.addAttribute("kantor", kantor);
        model.addAttribute("presensiHariIni", presensiService.getPresensiHariIni(currentUser).orElse(null));
        model.addAttribute("riwayatSaya", presensiService.getRiwayatSaya(currentUser));
        return "presensi";
    }

    @PostMapping("/presensi/check-in")
    public String checkIn(@ModelAttribute("currentUser") Karyawan currentUser,
                          @RequestParam TipeMetodePresensi metode,
                          @RequestParam(required = false) Double latitude,
                          @RequestParam(required = false) Double longitude,
                          @RequestParam(required = false) String qrToken,
                          @RequestParam(required = false) String catatan,
                          RedirectAttributes ra) {
        try {
            presensiService.checkIn(
                    currentUser,
                    metode,
                    new PermintaanPresensi(latitude, longitude, qrToken, catatan, null)
            );
            ra.addFlashAttribute("successMessage", "Check-In berhasil dicatat melalui " + metode.getLabel() + ".");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/presensi";
    }

    @PostMapping("/presensi/check-out")
    public String checkOut(@ModelAttribute("currentUser") Karyawan currentUser, RedirectAttributes ra) {
        try {
            presensiService.checkOut(currentUser);
            ra.addFlashAttribute("successMessage", "Check-Out berhasil dicatat. Terima kasih atas kerja Anda hari ini.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/presensi";
    }

    @GetMapping("/api/qr/current")
    @ResponseBody
    public QrInfoDto currentQr() {
        return new QrInfoDto(
                qrTokenService.getTokenAktif(),
                qrTokenService.getSisaDetik(),
                qrTokenService.getQrImageBase64()
        );
    }

    @PostMapping("/api/qr/decode")
    @ResponseBody
    public QrDecodeResponse decodeQr(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return new QrDecodeResponse(false, null, "Gambar QR tidak ditemukan.");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            return new QrDecodeResponse(false, null, "Ukuran gambar maksimal 5 MB.");
        }
        try {
            return qrTokenService.decodeQrImage(file.getBytes())
                    .map(code -> new QrDecodeResponse(true, code, "Kode QR terdeteksi."))
                    .orElseGet(() -> new QrDecodeResponse(false, null, "Kode QR tidak terbaca pada gambar."));
        } catch (IOException e) {
            return new QrDecodeResponse(false, null, "Gagal membaca file gambar.");
        }
    }
}
