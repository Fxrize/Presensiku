package com.presensi.service;

import com.presensi.domain.entity.AuditLog;
import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.TipeShift;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.domain.karyawan.KaryawanKontrak;
import com.presensi.domain.karyawan.KaryawanMagang;
import com.presensi.domain.karyawan.KaryawanTetap;
import com.presensi.repository.AuditLogRepository;
import com.presensi.repository.KaryawanRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class KaryawanService {

    private static final Set<String> ALLOWED_AVATARS = Set.of("hr", "k1", "k2", "k3");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/png", "image/jpeg", "image/jpg", "image/webp", "image/gif"
    );

    private final KaryawanRepository karyawanRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    public KaryawanService(KaryawanRepository karyawanRepository,
                           AuditLogRepository auditLogRepository,
                           PasswordEncoder passwordEncoder,
                           Clock clock) {
        this.karyawanRepository = karyawanRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    public List<Karyawan> findAllFiltered(String query, String tipeFilter) {
        String q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        return karyawanRepository.findAllByOrderByIdAsc().stream()
                .filter(k -> q.isEmpty()
                        || k.getNama().toLowerCase(Locale.ROOT).contains(q)
                        || k.getNip().toLowerCase(Locale.ROOT).contains(q)
                        || k.getDepartemen().toLowerCase(Locale.ROOT).contains(q)
                        || k.getEmail().toLowerCase(Locale.ROOT).contains(q))
                .filter(k -> tipeFilter == null || tipeFilter.isBlank() || k.getKodeTipe().equalsIgnoreCase(tipeFilter))
                .toList();
    }

    @Transactional
    public Karyawan tambahKaryawan(String tipe, String nip, String nama, String email,
                                   String departemen, String jabatan, TipeShift tipeShift,
                                   RolePengguna role, String passwordPolos, Karyawan admin) {
        if (karyawanRepository.existsByNipIgnoreCase(nip.trim())) {
            throw new IllegalArgumentException("NIP " + nip + " sudah terdaftar.");
        }
        if (karyawanRepository.existsByEmailIgnoreCase(email.trim())) {
            throw new IllegalArgumentException("Email " + email + " sudah digunakan.");
        }

        if (passwordPolos == null || passwordPolos.trim().length() < 6) {
            throw new IllegalArgumentException("Kata sandi awal wajib diisi minimal 6 karakter.");
        }
        String hash = passwordEncoder.encode(passwordPolos.trim());
        Karyawan baru = switch (tipe.toUpperCase(Locale.ROOT)) {
            case "KONTRAK" -> new KaryawanKontrak(nip.trim(), nama.trim(), email.trim(), hash,
                    departemen.trim(), jabatan.trim(), role, tipeShift, "k2");
            case "MAGANG" -> new KaryawanMagang(nip.trim(), nama.trim(), email.trim(), hash,
                    departemen.trim(), jabatan.trim(), role, tipeShift, "k3");
            default -> new KaryawanTetap(nip.trim(), nama.trim(), email.trim(), hash,
                    departemen.trim(), jabatan.trim(), role, tipeShift, "k1");
        };

        Karyawan saved = karyawanRepository.save(baru);
        auditLogRepository.save(new AuditLog(
                admin.getNama(),
                "TAMBAH_KARYAWAN",
                admin.getNama() + " menambahkan " + saved.getNama() + " (" + saved.getLabelStatusKerja() + ").",
                LocalDateTime.now(clock)
        ));
        return saved;
    }

    @Transactional
    public void toggleAktif(Long karyawanId, Karyawan admin) {
        Karyawan k = karyawanRepository.findById(karyawanId)
                .orElseThrow(() -> new IllegalArgumentException("Karyawan tidak ditemukan."));
        if (k.getId().equals(admin.getId())) {
            throw new IllegalStateException("Tidak dapat menonaktifkan akun Anda sendiri.");
        }
        k.setAktif(!k.isAktif());
        karyawanRepository.save(k);
        auditLogRepository.save(new AuditLog(
                admin.getNama(),
                "UBAH_STATUS_AKUN",
                admin.getNama() + " mengubah status " + k.getNama() + " menjadi " + (k.isAktif() ? "Aktif" : "Nonaktif") + ".",
                LocalDateTime.now(clock),
                k.getId()
        ));
    }

    @Transactional
    public void pilihAvatarBawaan(Karyawan user, String avatarKey) {
        if (!ALLOWED_AVATARS.contains(avatarKey)) {
            throw new IllegalArgumentException("Pilihan avatar tidak valid.");
        }
        user.setAvatarKey(avatarKey);
        user.setFotoProfilPath(null);
        karyawanRepository.save(user);
    }

    @Transactional
    public void uploadFotoProfil(Karyawan user, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Pilih file gambar terlebih dahulu.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Format file harus berupa gambar (PNG, JPG, WEBP, atau GIF).");
        }
        String ext = switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
        try {
            Path avatarDir = Paths.get(uploadDir, "avatars").toAbsolutePath().normalize();
            Files.createDirectories(avatarDir);
            String filename = "avatar-" + user.getId() + "-" + UUID.randomUUID().toString().substring(0, 8) + ext;
            Path target = avatarDir.resolve(filename);
            file.transferTo(target);

            user.setFotoProfilPath("/uploads/avatars/" + filename);
            karyawanRepository.save(user);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menyimpan foto profil.", e);
        }
    }

    @Transactional
    public void resetFotoProfil(Karyawan user) {
        user.setFotoProfilPath(null);
        user.setAvatarKey(user.isAdmin() ? "hr" : switch (user.getKodeTipe()) {
            case "KONTRAK" -> "k2";
            case "MAGANG" -> "k3";
            default -> "k1";
        });
        karyawanRepository.save(user);
    }

    @Transactional
    public void ubahPassword(Karyawan user, String passwordLama, String passwordBaru) {
        if (passwordLama == null || !passwordEncoder.matches(passwordLama, user.getPasswordHash())) {
            throw new IllegalArgumentException("Kata sandi lama tidak sesuai.");
        }
        if (passwordBaru == null || passwordBaru.trim().length() < 6) {
            throw new IllegalArgumentException("Kata sandi baru minimal 6 karakter.");
        }
        user.setPasswordHash(passwordEncoder.encode(passwordBaru.trim()));
        karyawanRepository.save(user);
        auditLogRepository.save(new AuditLog(
                user.getNama(),
                "UBAH_SANDI",
                user.getNama() + " memperbarui kata sandi akun.",
                LocalDateTime.now(clock),
                user.getId()
        ));
    }
}
