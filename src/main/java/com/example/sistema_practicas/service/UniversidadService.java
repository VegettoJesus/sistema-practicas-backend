package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.UniversidadDTO;

import java.util.List;
import java.util.UUID;

public interface UniversidadService {

    List<UniversidadDTO> listarTodas();

    List<UniversidadDTO> listarActivas();

    UniversidadDTO obtenerPorId(UUID id);

    UniversidadDTO crear(UniversidadDTO dto);

    UniversidadDTO actualizar(UUID id, UniversidadDTO dto);

    void eliminar(UUID id);
}