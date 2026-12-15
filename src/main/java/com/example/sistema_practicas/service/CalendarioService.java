package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.CalendarioDTO;

import java.util.List;
import java.util.UUID;

public interface CalendarioService {

    List<CalendarioDTO> listarTodos();

    CalendarioDTO obtenerPorId(UUID id);

    CalendarioDTO crear(CalendarioDTO dto);

    CalendarioDTO actualizar(UUID id, CalendarioDTO dto);

    void eliminar(UUID id);
}