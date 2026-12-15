package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.AsistenciaHistorialDTO;

import java.util.List;
import java.util.UUID;

public interface AsistenciaHistorialService {

    List<AsistenciaHistorialDTO> listarPorAsistencia(UUID asistenciaId);
}