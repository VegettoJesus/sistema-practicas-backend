package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.TipoDocumentoDTO;

import java.util.List;
import java.util.UUID;

public interface TipoDocumentoService {

    List<TipoDocumentoDTO> listarTodos();

    List<TipoDocumentoDTO> listarActivos();

    TipoDocumentoDTO obtenerPorId(UUID id);

    TipoDocumentoDTO crear(TipoDocumentoDTO dto);

    TipoDocumentoDTO actualizar(UUID id, TipoDocumentoDTO dto);

    void eliminar(UUID id);
}