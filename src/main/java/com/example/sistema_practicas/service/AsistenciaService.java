package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.AsistenciaDTO;

import java.util.List;
import java.util.UUID;

public interface AsistenciaService {

    List<AsistenciaDTO> listarTodas();

    List<AsistenciaDTO> listarPorSupervisor(UUID supervisorId);

    List<AsistenciaDTO> listarPorPracticante(UUID practicanteId);

    AsistenciaDTO obtenerPorId(UUID id);

    AsistenciaDTO registrar(AsistenciaDTO dto, UUID registradoPorId);

    void eliminar(UUID id);

    List<AsistenciaDTO> listarMisAsistencias(UUID usuarioId);

    AsistenciaDTO actualizar(UUID id, AsistenciaDTO dto, UUID usuarioId);
}