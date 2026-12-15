package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.PracticantePeriodo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PracticantePeriodoRepository extends JpaRepository<PracticantePeriodo, UUID> {

    boolean existsByPracticanteIdAndPeriodoId(UUID practicanteId, UUID periodoId);

    Optional<PracticantePeriodo> findByPracticanteIdAndPeriodoId(UUID practicanteId, UUID periodoId);

    List<PracticantePeriodo> findByPracticanteId(UUID practicanteId);

    List<PracticantePeriodo> findByPeriodoId(UUID periodoId);

    /** ¿Cuántas asignaciones tiene un periodo? (para validar borrado en cascada) */
    @Query("SELECT COUNT(pp) FROM PracticantePeriodo pp WHERE pp.periodo.id = :periodoId")
    long countByPeriodoId(@Param("periodoId") UUID periodoId);

    /** Borra todas las asignaciones de un periodo (útil al eliminar un periodo). */
    @Modifying
    @Query("DELETE FROM PracticantePeriodo pp WHERE pp.periodo.id = :periodoId")
    void deleteByPeriodoId(@Param("periodoId") UUID periodoId);
}