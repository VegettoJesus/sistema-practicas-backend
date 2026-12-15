package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.FeriadoDTO;

import java.util.List;
import java.util.UUID;

public interface FeriadoService {

    List<FeriadoDTO> listarTodos();

    List<FeriadoDTO> listarActivos();

    FeriadoDTO obtenerPorId(UUID id);

    FeriadoDTO crear(FeriadoDTO dto);

    FeriadoDTO actualizar(UUID id, FeriadoDTO dto);

    void eliminar(UUID id);
}