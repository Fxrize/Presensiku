package com.presensi;

import com.presensi.repository.KaryawanRepository;
import com.presensi.service.RekapService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.YearMonth;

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
    private RekapService rekapService;

    @Test
    void contextLoadsDanAdminAwalTersedia() {
        assertTrue(karyawanRepository.count() >= 1);
        assertTrue(karyawanRepository.findByEmailIgnoreCase("admin@presensi.id").isPresent());
        assertFalse(rekapService.hitungRekapBulanan(YearMonth.now()).isEmpty());
    }
}
