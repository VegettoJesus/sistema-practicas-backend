package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.InstitutoDTO;

import java.util.List;
import java.util.UUID;

public interface InstitutoService {

    List<InstitutoDTO> listarTodos();

    List<InstitutoDTO> listarActivos();

    InstitutoDTO obtenerPorId(UUID id);

    InstitutoDTO crear(InstitutoDTO dto);

    InstitutoDTO actualizar(UUID id, InstitutoDTO dto);

    void eliminar(UUID id);
}