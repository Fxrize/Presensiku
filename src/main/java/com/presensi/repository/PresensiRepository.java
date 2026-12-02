package com.presensi.repository;

import com.presensi.domain.entity.Presensi;
import com.presensi.domain.karyawan.Karyawan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PresensiRepository extends JpaRepository<Presensi, Long> {

    Optional<Presensi> findByKaryawanAndTanggal(Karyawan karyawan, LocalDate tanggal);

    List<Presensi> findByTanggalOrderByWaktuMasukDesc(LocalDate tanggal);

    List<Presensi> findByTanggalBetweenOrderByTanggalDescWaktuMasukDesc(LocalDate start, LocalDate end);

    List<Presensi> findByKaryawanAndTanggalBetweenOrderByTanggalDesc(Karyawan karyawan, LocalDate start, LocalDate end);

    List<Presensi> findTop15ByOrderByTanggalDescWaktuMasukDesc();

    List<Presensi> findTop15ByKaryawanOrderByTanggalDesc(Karyawan karyawan);
}
