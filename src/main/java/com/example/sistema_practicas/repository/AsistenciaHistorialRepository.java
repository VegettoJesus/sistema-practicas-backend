package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.AsistenciaHistorial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AsistenciaHistorialRepository extends JpaRepository<AsistenciaHistorial, UUID> {

    // Para listar el historial de una asistencia específica, ordenado del más reciente al más antiguo
    List<AsistenciaHistorial> findByAsistenciaIdOrderByFechaDesc(UUID asistenciaId);
}