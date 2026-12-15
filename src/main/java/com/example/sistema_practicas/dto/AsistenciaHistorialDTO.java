package com.example.sistema_practicas.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AsistenciaHistorialDTO {

    private UUID id;
    private UUID asistenciaId;
    private String campoModificado;
    private String valorAnterior;
    private String valorNuevo;

    private UUID modificadoPorId;
    private String modificadoPorNombre;

    private LocalDateTime fecha;
}