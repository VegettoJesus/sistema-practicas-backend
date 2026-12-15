package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.CriterioEvaluacionDTO;

import java.util.List;
import java.util.UUID;

public interface CriterioEvaluacionService {

    List<CriterioEvaluacionDTO> listarTodos();

    List<CriterioEvaluacionDTO> listarPorArea(UUID areaId);

    CriterioEvaluacionDTO obtenerPorId(UUID id);

    CriterioEvaluacionDTO crear(CriterioEvaluacionDTO dto);

    CriterioEvaluacionDTO actualizar(UUID id, CriterioEvaluacionDTO dto);

    void eliminar(UUID id);

    List<CriterioEvaluacionDTO> listarGlobales();
}