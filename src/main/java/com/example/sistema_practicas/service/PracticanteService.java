package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.PracticanteDTO;

import java.util.List;
import java.util.UUID;

public interface PracticanteService {

    List<PracticanteDTO> listarTodos();

    PracticanteDTO obtenerPorId(UUID id);

    PracticanteDTO obtenerPorUsuarioId(UUID usuarioId);

    PracticanteDTO crear(PracticanteDTO dto);

    PracticanteDTO actualizar(UUID id, PracticanteDTO dto);

    void eliminar(UUID id);

    List<PracticanteDTO> listarPorSupervisor(UUID supervisorId);

    List<UUID> listarTodosUsuarioIds();
}