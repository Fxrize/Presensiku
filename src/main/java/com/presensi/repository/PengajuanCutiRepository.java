package com.presensi.repository;

import com.presensi.domain.entity.PengajuanCuti;
import com.presensi.domain.enums.StatusPengajuan;
import com.presensi.domain.karyawan.Karyawan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PengajuanCutiRepository extends JpaRepository<PengajuanCuti, Long> {

    List<PengajuanCuti> findAllByOrderByDibuatPadaDesc();

    List<PengajuanCuti> findByKaryawanOrderByDibuatPadaDesc(Karyawan karyawan);

    long countByStatus(StatusPengajuan status);

    long countByKaryawanAndStatus(Karyawan karyawan, StatusPengajuan status);
}
