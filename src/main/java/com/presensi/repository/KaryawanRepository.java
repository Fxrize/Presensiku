package com.presensi.repository;

import com.presensi.domain.karyawan.Karyawan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KaryawanRepository extends JpaRepository<Karyawan, Long> {

    Optional<Karyawan> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByNipIgnoreCase(String nip);

    List<Karyawan> findByAktifTrueOrderByNamaAsc();

    List<Karyawan> findAllByOrderByIdAsc();
}
