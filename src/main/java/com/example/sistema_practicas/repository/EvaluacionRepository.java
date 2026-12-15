package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EvaluacionRepository extends JpaRepository<Evaluacion, UUID> {

    List<Evaluacion> findByActivoTrueOrderByCreatedAtDesc();

    List<Evaluacion> findByPracticanteSupervisorIdAndActivoTrueOrderByCreatedAtDesc(UUID supervisorId);
    List<Evaluacion> findByPracticanteIdAndActivoTrueOrderByCreatedAtDesc(UUID practicanteId);
    List<Evaluacion> findByPeriodoIdAndActivoTrueOrderByCreatedAtDesc(UUID periodoId);
    List<Evaluacion> findByEvaluadorIdAndActivoTrueOrderByCreatedAtDesc(UUID evaluadorId);
    List<Evaluacion> findByPracticanteIdAndPeriodoIdAndActivoTrue(UUID practicanteId, UUID periodoId);
    List<Evaluacion> findByPracticanteIdAndActivoTrueOrderByPeriodoFechaInicioDesc(UUID practicanteId);
    boolean existsByPracticanteIdAndEvaluadorIdAndPeriodoIdAndActivoTrue(
            UUID practicanteId, UUID evaluadorId, UUID periodoId);
    long countByPracticanteIdAndPeriodoIdAndActivoTrue(UUID practicanteId, UUID periodoId);
}