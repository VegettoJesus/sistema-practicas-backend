package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.PracticantePeriodoDTO;

import java.util.List;
import java.util.UUID;

public interface PracticantePeriodoService {

    List<PracticantePeriodoDTO> listarTodos();

    List<PracticantePeriodoDTO> listarPorPracticante(UUID practicanteId);

    List<PracticantePeriodoDTO> listarPorPeriodo(UUID periodoId);

    PracticantePeriodoDTO obtenerPorId(UUID id);

    PracticantePeriodoDTO asignar(PracticantePeriodoDTO dto);

    void desasignar(UUID id);

    void desasignarPorPar(UUID practicanteId, UUID periodoId);
}