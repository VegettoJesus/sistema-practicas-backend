package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Area;
import com.example.sistema_practicas.entity.CriterioEvaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CriterioEvaluacionRepository extends JpaRepository<CriterioEvaluacion, UUID> {

    List<CriterioEvaluacion> findByAreaId(UUID areaId);

    /** criterios del área + los globales (area == null) */
    @Query("""
        SELECT c FROM CriterioEvaluacion c
        WHERE (c.area.id = :areaId OR c.area IS NULL)
        ORDER BY c.nombre ASC
        """)
    List<CriterioEvaluacion> findByAreaIdOrGlobal(@Param("areaId") UUID areaId);

    /** solo criterios globales */
    @Query("SELECT c FROM CriterioEvaluacion c WHERE c.area IS NULL ORDER BY c.nombre ASC")
    List<CriterioEvaluacion> findGlobales();

    /** valida duplicado respetando null como "todos" */
    @Query("""
        SELECT COUNT(c) > 0 FROM CriterioEvaluacion c
        WHERE LOWER(c.nombre) = LOWER(:nombre)
          AND (:areaId IS NULL AND c.area IS NULL OR c.area.id = :areaId)
        """)
    boolean existsByNombreIgnoreCaseAndArea(
            @Param("areaId") UUID areaId,
            @Param("nombre") String nombre
    );
}