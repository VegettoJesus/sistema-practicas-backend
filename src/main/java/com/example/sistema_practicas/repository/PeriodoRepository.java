package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Periodo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PeriodoRepository extends JpaRepository<Periodo, UUID> {

    boolean existsByNombreIgnoreCase(String nombre);

    List<Periodo> findByActivoTrue();

    /** Periodo activo que contiene la fecha indicada (útil para "periodo actual"). */
    @Query("""
            SELECT p FROM Periodo p
            WHERE p.activo = true
              AND :fecha BETWEEN p.fechaInicio AND p.fechaFin
            """)
    Optional<Periodo> findActivoPorFecha(@Param("fecha") LocalDate fecha);
}