package com.example.sistema_practicas.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class NotificacionDTO {
    private UUID id;
    private UUID usuarioId;
    private String tipo;
    private String titulo;
    private String mensaje;
    private Boolean leida;
    private LocalDateTime createdAt;
}