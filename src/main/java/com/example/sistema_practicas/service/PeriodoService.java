package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.PeriodoDTO;

import java.util.List;
import java.util.UUID;

public interface PeriodoService {

    List<PeriodoDTO> listarTodos();

    List<PeriodoDTO> listarActivos();

    PeriodoDTO obtenerPorId(UUID id);

    PeriodoDTO obtenerActual();

    PeriodoDTO crear(PeriodoDTO dto);

    PeriodoDTO actualizar(UUID id, PeriodoDTO dto);

    void eliminar(UUID id);
}