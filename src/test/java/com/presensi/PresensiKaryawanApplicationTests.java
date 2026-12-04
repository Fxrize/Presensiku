package com.presensi;

import com.presensi.config.GlobalModelAdvice;
import com.presensi.domain.entity.AuditLog;
import com.presensi.domain.enums.RolePengguna;
import com.presensi.domain.enums.TipeShift;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.domain.karyawan.KaryawanTetap;
import com.presensi.repository.AuditLogRepository;
import com.presensi.repository.KaryawanRepository;
import com.presensi.service.RekapService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:presensi_test;DB_CLOSE_DELAY=-1",
        "spring.h2.console.enabled=false"
})
class PresensiKaryawanApplicationTests {

    @Autowired
    private KaryawanRepository karyawanRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private GlobalModelAdvice globalModelAdvice;

    @Autowired
    private RekapService rekapService;

    @Test
    void contextLoadsDanAdminAwalTersedia() {
        assertTrue(karyawanRepository.count() >= 1);
        assertTrue(karyawanRepository.findByEmailIgnoreCase("admin@presensi.id").isPresent());
        assertFalse(rekapService.hitungRekapBulanan(YearMonth.now()).isEmpty());
    }

    @Test
    @Transactional
    void notifikasiDifilterSesuaiPeranPengguna() {
        Karyawan empA = karyawanRepository.save(new KaryawanTetap(
                "T-101", "Budi", "budi.notif@presensi.id", "hash", "Operasional", "Staf",
                RolePengguna.ROLE_KARYAWAN, TipeShift.REGULER, "k1"
        ));
        Karyawan empB = karyawanRepository.save(new KaryawanTetap(
                "T-102", "Sinta", "sinta.notif@presensi.id", "hash", "Keuangan", "Staf",
                RolePengguna.ROLE_KARYAWAN, TipeShift.REGULER, "k1"
        ));

        LocalDateTime baseTime = LocalDateTime.now();
        String hrSummary = "Administrator HR menambahkan Budi (Karyawan Tetap).";
        String empASummary = "Budi Check-In Lokasi GPS pukul 07:55 (Hadir).";
        String empBSummary = "Sinta Check-In Kode QR pukul 07:58 (Hadir).";

        auditLogRepository.save(new AuditLog("Administrator HR", "TAMBAH_KARYAWAN", hrSummary, baseTime.plusSeconds(1), null));
        auditLogRepository.save(new AuditLog("Budi", "CHECK_IN", empASummary, baseTime.plusSeconds(2), empA.getId()));
        auditLogRepository.save(new AuditLog("Sinta", "CHECK_IN", empBSummary, baseTime.plusSeconds(3), empB.getId()));

        Authentication adminAuth = new UsernamePasswordAuthenticationToken(
                "admin@presensi.id", "N/A", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Authentication empAAuth = new UsernamePasswordAuthenticationToken(
                empA.getEmail(), "N/A", List.of(new SimpleGrantedAuthority("ROLE_KARYAWAN")));
        Authentication empBAuth = new UsernamePasswordAuthenticationToken(
                empB.getEmail(), "N/A", List.of(new SimpleGrantedAuthority("ROLE_KARYAWAN")));

        List<String> adminNotifs = globalModelAdvice.notifList(adminAuth);
        assertTrue(adminNotifs.contains(hrSummary));
        assertTrue(adminNotifs.contains(empASummary));
        assertTrue(adminNotifs.contains(empBSummary));

        List<String> empANotifs = globalModelAdvice.notifList(empAAuth);
        assertEquals(List.of(empASummary), empANotifs);

        List<String> empBNotifs = globalModelAdvice.notifList(empBAuth);
        assertEquals(List.of(empBSummary), empBNotifs);
    }
}
