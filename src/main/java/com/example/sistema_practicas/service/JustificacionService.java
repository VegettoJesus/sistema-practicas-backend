package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.JustificacionDTO;

import java.util.List;
import java.util.UUID;

public interface JustificacionService {

    List<JustificacionDTO> listarTodas();

    List<JustificacionDTO> listarPendientes();

    List<JustificacionDTO> listarPorAsistencia(UUID asistenciaId);

    List<JustificacionDTO> listarPorPracticante(UUID practicanteId);

    List<JustificacionDTO> listarMisJustificaciones(UUID usuarioId);

    JustificacionDTO obtenerPorId(UUID id);

    JustificacionDTO crear(JustificacionDTO dto, UUID usuarioId);

    JustificacionDTO aprobar(UUID id, UUID aprobadorId);

    JustificacionDTO rechazar(UUID id, String motivo, UUID aprobadorId);

    void eliminar(UUID id, UUID usuarioId);
}