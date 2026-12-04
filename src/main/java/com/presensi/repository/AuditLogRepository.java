package com.presensi.repository;

import com.presensi.domain.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findTop20ByOrderByWaktuDesc();

    List<AuditLog> findTop10ByTargetKaryawanIdOrderByWaktuDesc(Long targetKaryawanId);
}
