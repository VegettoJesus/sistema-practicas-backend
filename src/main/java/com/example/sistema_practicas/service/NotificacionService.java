package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.NotificacionDTO;
import java.util.List;
import java.util.UUID;

public interface NotificacionService {

    List<NotificacionDTO> listarMisNotificaciones(UUID usuarioId);

    long contarNoLeidas(UUID usuarioId);

    void marcarComoLeida(UUID notificacionId, UUID usuarioId);

    void crearNotificacion(UUID usuarioId, String tipo, String titulo, String mensaje);
}