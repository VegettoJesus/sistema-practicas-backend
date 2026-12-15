package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.NotaBulkDTO;
import com.example.sistema_practicas.dto.NotaDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface NotaService {

    List<NotaDTO> listarPorEvaluacion(UUID evaluacionId);

    NotaDTO obtenerPorId(UUID id);

    NotaDTO crear(UUID evaluacionId, NotaDTO dto);

    NotaDTO actualizar(UUID id, NotaDTO dto);

    List<NotaDTO> guardarBulk(NotaBulkDTO dto);

    void eliminar(UUID id);

    BigDecimal calcularPromedio(UUID evaluacionId);

    BigDecimal calcularPromedioGeneralPracticante(UUID practicanteId);
}