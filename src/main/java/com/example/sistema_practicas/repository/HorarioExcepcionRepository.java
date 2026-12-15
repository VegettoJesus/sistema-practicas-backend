package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.HorarioExcepcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HorarioExcepcionRepository extends JpaRepository<HorarioExcepcion, UUID> {

    boolean existsByPracticanteIdAndFecha(UUID practicanteId, LocalDate fecha);

    Optional<HorarioExcepcion> findByPracticanteIdAndFecha(UUID practicanteId, LocalDate fecha);

    List<HorarioExcepcion> findByPracticanteIdOrderByFechaDesc(UUID practicanteId);

    List<HorarioExcepcion> findByPracticanteIdAndActivoTrueOrderByFechaDesc(UUID practicanteId);

    /** Excepciones activas de un practicante en un rango de fechas (para calendario). */
    @Query("""
            SELECT e FROM HorarioExcepcion e
            WHERE e.practicante.id = :practicanteId
              AND e.activo = true
              AND e.fecha BETWEEN :desde AND :hasta
            ORDER BY e.fecha ASC
            """)
    List<HorarioExcepcion> findActivasEnRango(
            @Param("practicanteId") UUID practicanteId,
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta);

    /** Excepción activa de un practicante para hoy (útil al calcular asistencia). */
    @Query("""
            SELECT e FROM HorarioExcepcion e
            WHERE e.practicante.id = :practicanteId
              AND e.fecha = :fecha
              AND e.activo = true
            """)
    Optional<HorarioExcepcion> findActivaPorFecha(
            @Param("practicanteId") UUID practicanteId,
            @Param("fecha") LocalDate fecha);
}