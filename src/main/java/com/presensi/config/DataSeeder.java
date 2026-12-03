package com.presensi.config;

import com.presensi.domain.entity.PengaturanKantor;
import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.TipeShift;
import com.presensi.domain.karyawan.KaryawanTetap;
import com.presensi.repository.KaryawanRepository;
import com.presensi.repository.PengaturanKantorRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Inisialisasi awal sistem saat database masih kosong:
 * mengatur lokasi Universitas Muhammadiyah Purwokerto dan satu akun Administrator HR pertama.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final KaryawanRepository karyawanRepository;
    private final PengaturanKantorRepository kantorRepository;
    private final PasswordEncoder passwordEncoder;
    private final String initialAdminPassword;

    public DataSeeder(KaryawanRepository karyawanRepository,
                      PengaturanKantorRepository kantorRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.admin-password:Admin@2026}") String initialAdminPassword) {
        this.karyawanRepository = karyawanRepository;
        this.kantorRepository = kantorRepository;
        this.passwordEncoder = passwordEncoder;
        this.initialAdminPassword = initialAdminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (kantorRepository.count() == 0) {
            kantorRepository.save(new PengaturanKantor(
                    "Universitas Muhammadiyah Purwokerto",
                    "Jl. KH. Ahmad Dahlan, Dukuhwaluh, Kembaran, Banyumas, Jawa Tengah",
                    -7.413761,
                    109.272970,
                    200
            ));
        } else {
            kantorRepository.findAll().stream().findFirst().ifPresent(k -> {
                if ("Kantor Pusat Jakarta".equals(k.getNamaKantor())) {
                    k.setNamaKantor("Universitas Muhammadiyah Purwokerto");
                    k.setAlamat("Jl. KH. Ahmad Dahlan, Dukuhwaluh, Kembaran, Banyumas, Jawa Tengah");
                    k.setLatitude(-7.413761);
                    k.setLongitude(109.272970);
                    k.setRadiusMeter(200);
                    kantorRepository.save(k);
                }
            });
        }

        if (karyawanRepository.count() == 0) {
            String passHash = passwordEncoder.encode(initialAdminPassword);
            karyawanRepository.save(new KaryawanTetap(
                    "EMP-001",
                    "Administrator HR",
                    "admin@presensi.id",
                    passHash,
                    "Human Resources",
                    "HR Manager",
                    RolePengguna.ROLE_ADMIN,
                    TipeShift.REGULER,
                    "hr"
            ));
        }
    }
}
