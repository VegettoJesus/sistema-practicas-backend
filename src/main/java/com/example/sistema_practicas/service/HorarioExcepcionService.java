package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.HorarioExcepcionDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface HorarioExcepcionService {

    List<HorarioExcepcionDTO> listarTodos();

    List<HorarioExcepcionDTO> listarPorPracticante(UUID practicanteId);

    List<HorarioExcepcionDTO> listarActivasPorPracticante(UUID practicanteId);

    List<HorarioExcepcionDTO> listarEnRango(UUID practicanteId, LocalDate desde, LocalDate hasta);

    List<HorarioExcepcionDTO> listarMisExcepciones(UUID usuarioId);

    HorarioExcepcionDTO obtenerPorId(UUID id);

    HorarioExcepcionDTO crear(HorarioExcepcionDTO dto, UUID registradoPorId);

    HorarioExcepcionDTO actualizar(UUID id, HorarioExcepcionDTO dto);

    void eliminar(UUID id);

    HorarioExcepcionDTO obtenerMiExcepcionHoy(UUID usuarioId);
}