package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Nota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotaRepository extends JpaRepository<Nota, UUID> {

    List<Nota> findByEvaluacionId(UUID evaluacionId);

    Optional<Nota> findByEvaluacionIdAndCriterioId(UUID evaluacionId, UUID criterioId);

    boolean existsByEvaluacionIdAndCriterioId(UUID evaluacionId, UUID criterioId);

    boolean existsByCriterioId(UUID criterioId);

    /** Suma total de puntajes obtenidos en la evaluación. */
    @Query("SELECT COALESCE(SUM(n.puntaje), 0) FROM Nota n WHERE n.evaluacion.id = :evaluacionId")
    BigDecimal sumarPuntajePorEvaluacion(@Param("evaluacionId") UUID evaluacionId);

    /** Suma total de pesos aplicados (debería dar 100 si la evaluación está completa). */
    @Query("SELECT COALESCE(SUM(n.pesoAplicado), 0) FROM Nota n WHERE n.evaluacion.id = :evaluacionId")
    BigDecimal sumarPesoAplicadoPorEvaluacion(@Param("evaluacionId") UUID evaluacionId);

    /** Suma de puntajes de TODAS las evaluaciones de un practicante (solo evaluaciones COMPLETADAS). */
    @Query("""
            SELECT COALESCE(SUM(n.puntaje), 0) FROM Nota n
            WHERE n.evaluacion.practicante.id = :practicanteId
              AND n.evaluacion.estado = 'COMPLETADA'
              AND n.evaluacion.activo = true
            """)
    BigDecimal sumarPuntajePorPracticante(@Param("practicanteId") UUID practicanteId);

    /** Suma de pesos aplicados de TODAS las evaluaciones de un practicante (COMPLETADAS). */
    @Query("""
            SELECT COALESCE(SUM(n.pesoAplicado), 0) FROM Nota n
            WHERE n.evaluacion.practicante.id = :practicanteId
              AND n.evaluacion.estado = 'COMPLETADA'
              AND n.evaluacion.activo = true
            """)
    BigDecimal sumarPesoAplicadoPorPracticante(@Param("practicanteId") UUID practicanteId);

    @Query("""
        SELECT n FROM Nota n
        WHERE n.evaluacion.practicante.id = :practicanteId
          AND n.evaluacion.estado = 'COMPLETADA'
          AND n.evaluacion.activo = true
    """)
        List<Nota> findByPracticanteIdAndEvaluacionCompletada(@Param("practicanteId") UUID practicanteId);
}