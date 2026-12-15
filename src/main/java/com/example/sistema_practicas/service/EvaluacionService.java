package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.EvaluacionDTO;

import java.util.List;
import java.util.UUID;

public interface EvaluacionService {

    List<EvaluacionDTO> listarTodas();

    List<EvaluacionDTO> listarPorSupervisor(UUID supervisorId);

    List<EvaluacionDTO> listarPorPracticante(UUID practicanteId);

    List<EvaluacionDTO> listarPorPeriodo(UUID periodoId);

    List<EvaluacionDTO> listarPorEvaluador(UUID evaluadorId);

    List<EvaluacionDTO> listarMisEvaluaciones(UUID usuarioId);

    EvaluacionDTO obtenerPorId(UUID id);

    EvaluacionDTO crear(EvaluacionDTO dto, UUID creadorId);

    EvaluacionDTO actualizar(UUID id, EvaluacionDTO dto);

    EvaluacionDTO finalizar(UUID id);

    EvaluacionDTO anular(UUID id);

    void eliminar(UUID id);
}