package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Justificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface JustificacionRepository extends JpaRepository<Justificacion, UUID> {

    List<Justificacion> findByActivoTrueOrderByCreatedAtDesc();

    List<Justificacion> findByEstadoAndActivoTrueOrderByCreatedAtAsc(String estado);

    List<Justificacion> findByAsistenciaIdAndActivoTrue(UUID asistenciaId);

    List<Justificacion> findByAsistenciaPracticanteIdAndActivoTrueOrderByCreatedAtDesc(
            UUID practicanteId);

    List<Justificacion> findByAsistenciaPracticanteUsuarioIdAndActivoTrueOrderByCreatedAtDesc(
            UUID usuarioId);

    boolean existsByAsistenciaIdAndEstadoInAndActivoTrue(
            UUID asistenciaId, Collection<String> estados);
}