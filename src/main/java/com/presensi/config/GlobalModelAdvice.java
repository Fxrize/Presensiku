package com.presensi.config;

import com.presensi.domain.entity.AuditLog;
import com.presensi.domain.enums.StatusPengajuan;
import com.presensi.domain.karyawan.Karyawan;
import com.presensi.repository.AuditLogRepository;
import com.presensi.repository.KaryawanRepository;
import com.presensi.repository.PengajuanCutiRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;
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

    @InitBinder("currentUser")
    public void preventCurrentUserBinding(WebDataBinder binder) {
        binder.setDisallowedFields("*");
    }

    @ModelAttribute("currentUser")
    public Karyawan currentUser(Authentication authentication) {
        return resolveCurrentUser(authentication);
    }

    @ModelAttribute("pendingCutiCount")
    public long pendingCutiCount(Authentication authentication) {
        Karyawan user = resolveCurrentUser(authentication);
        if (user == null) {
            return 0L;
        }
        if (user.isAdmin()) {
            return cutiRepository.countByStatus(StatusPengajuan.MENUNGGU);
        }
        return cutiRepository.countByKaryawanAndStatus(user, StatusPengajuan.MENUNGGU);
    }

    @ModelAttribute("activePath")
    public String activePath(HttpServletRequest request) {
        return request != null ? request.getRequestURI() : "/";
    }

    @ModelAttribute("notifList")
    public List<String> notifList(Authentication authentication) {
        Karyawan user = resolveCurrentUser(authentication);
        if (user == null) {
            return List.of();
        }
        List<AuditLog> logs = user.isAdmin()
                ? auditLogRepository.findTop20ByOrderByWaktuDesc()
                : auditLogRepository.findTop10ByTargetKaryawanIdOrderByWaktuDesc(user.getId());
        return logs.stream()
                .limit(4)
                .map(AuditLog::getRingkasan)
                .toList();
    }

    private Karyawan resolveCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return karyawanRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
    }
}
