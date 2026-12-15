package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, UUID> {

    List<Horario> findByPracticanteIdOrderByDiaSemanaAscHoraInicioAsc(UUID practicanteId);

    List<Horario> findByPracticanteIdAndActivoTrueOrderByDiaSemanaAscHoraInicioAsc(UUID practicanteId);

    /** Horarios activos del practicante en un día concreto (para validar solapamiento). */
    @Query("""
            SELECT h FROM Horario h
            WHERE h.practicante.id = :practicanteId
              AND h.diaSemana = :diaSemana
              AND h.activo = true
            """)
    List<Horario> findActivosByPracticanteAndDia(
            @Param("practicanteId") UUID practicanteId,
            @Param("diaSemana") Integer diaSemana);

    /** Horarios que aplican hoy (día de semana + fecha dentro de vigencia). */
    @Query("""
            SELECT h FROM Horario h
            WHERE h.practicante.id = :practicanteId
              AND h.activo = true
              AND h.diaSemana = :diaSemana
              AND h.vigenteDesde <= :fecha
              AND (h.vigenteHasta IS NULL OR h.vigenteHasta >= :fecha)
            ORDER BY h.horaInicio ASC
            """)
    List<Horario> findVigentesHoy(
            @Param("practicanteId") UUID practicanteId,
            @Param("diaSemana") Integer diaSemana,
            @Param("fecha") LocalDate fecha);
}