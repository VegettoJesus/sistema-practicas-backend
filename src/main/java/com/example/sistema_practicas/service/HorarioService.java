package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.HorarioDTO;

import java.util.List;
import java.util.UUID;

public interface HorarioService {

    List<HorarioDTO> listarTodos();

    List<HorarioDTO> listarPorPracticante(UUID practicanteId);

    List<HorarioDTO> listarActivosPorPracticante(UUID practicanteId);

    List<HorarioDTO> listarMisHorarios(UUID usuarioId);

    List<HorarioDTO> listarHoyPorPracticante(UUID practicanteId);

    HorarioDTO obtenerPorId(UUID id);

    HorarioDTO crear(HorarioDTO dto);

    HorarioDTO actualizar(UUID id, HorarioDTO dto);

    void eliminar(UUID id);

    List<HorarioDTO> listarMisHorariosHoy(UUID usuarioId);
}