package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, UUID> {

    List<Asistencia> findByActivoTrueOrderByFechaDesc();

    List<Asistencia> findByPracticanteSupervisorIdAndActivoTrueOrderByFechaDesc(UUID supervisorId);

    List<Asistencia> findByPracticanteIdAndActivoTrueOrderByFechaDesc(UUID practicanteId);
    List<Asistencia> findByPracticanteIdOrderByFechaDesc(UUID practicanteId);
    List<Asistencia> findByPracticanteIdAndFechaBetweenAndActivoTrue(
            UUID practicanteId, LocalDate inicio, LocalDate fin);
    boolean existsByPracticanteIdAndFechaAndActivoTrue(UUID practicanteId, LocalDate fecha);
    Optional<Asistencia> findByPracticante_IdAndFecha(UUID practicanteId, LocalDate fecha);
    List<Asistencia> findByPracticante_IdOrderByFechaDesc(UUID practicanteId);
    List<Asistencia> findByPracticanteIdAndFechaBetween(UUID practicanteId, LocalDate desde, LocalDate hasta);
}