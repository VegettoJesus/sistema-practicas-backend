package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.AreaDTO;

import java.util.List;
import java.util.UUID;

public interface AreaService {

    List<AreaDTO> listarTodas();

    List<AreaDTO> listarActivas();

    AreaDTO obtenerPorId(UUID id);

    AreaDTO crear(AreaDTO dto);

    AreaDTO actualizar(UUID id, AreaDTO dto);

    void eliminar(UUID id);
}