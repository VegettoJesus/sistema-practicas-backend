package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.EstadoObjetivo;
import com.example.sistema_practicas.entity.Objetivo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ObjetivoRepository extends JpaRepository<Objetivo, UUID> {

    @Query("""
        SELECT o FROM Objetivo o
        WHERE o.activo = true
        ORDER BY o.createdAt DESC
    """)
    List<Objetivo> listarTodosActivos();

    List<Objetivo> findByPracticanteIdAndActivoTrueOrderByCreatedAtDesc(UUID practicanteId);

    /** Todos los objetivos de los practicantes supervisados por este supervisor */
    @Query("""
        SELECT o FROM Objetivo o
        WHERE o.activo = true
          AND (o.supervisor.id = :supervisorId
               OR o.practicante.supervisor.id = :supervisorId)
        ORDER BY o.createdAt DESC
    """)
    List<Objetivo> listarPorSupervisor(@Param("supervisorId") UUID supervisorId);

    @Query("""
        SELECT o FROM Objetivo o
        WHERE o.id = :id AND o.activo = true
    """)
    Optional<Objetivo> findActivoById(@Param("id") UUID id);

    long countByPracticanteIdAndEstadoAndActivoTrue(UUID practicanteId, EstadoObjetivo estado);
}