package com.presensi.config;

import com.presensi.domain.enums.StatusPengajuan;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.repository.AuditLogRepository;
import com.presensi.repository.KaryawanRepository;
import com.presensi.repository.PengajuanCutiRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class GlobalModelAdvice {

    private final KaryawanRepository karyawanRepository;
    private final PengajuanCutiRepository cutiRepository;
    private final AuditLogRepository auditLogRepository;

    public GlobalModelAdvice(KaryawanRepository karyawanRepository,
                             PengajuanCutiRepository cutiRepository,
                             AuditLogRepository auditLogRepository) {
        this.karyawanRepository = karyawanRepository;
        this.cutiRepository = cutiRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @ModelAttribute("currentUser")
    public Karyawan currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return karyawanRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
    }

    @ModelAttribute("pendingCutiCount")
    public long pendingCutiCount() {
        return cutiRepository.countByStatus(StatusPengajuan.MENUNGGU);
    }

    @ModelAttribute("activePath")
    public String activePath(HttpServletRequest request) {
        return request != null ? request.getRequestURI() : "/";
    }

    @ModelAttribute("notifList")
    public List<String> notifList() {
        return auditLogRepository.findTop20ByOrderByWaktuDesc().stream()
                .limit(4)
                .map(log -> log.getRingkasan())
                .toList();
    }
}
