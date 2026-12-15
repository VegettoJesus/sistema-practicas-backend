package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class JustificacionDTO {

    private UUID id;

    @NotNull(message = "La asistencia es obligatoria")
    private UUID asistenciaId;

    private LocalDate asistenciaFecha;
    private String practicanteNombre;

    @NotBlank(message = "El tipo de justificación es obligatorio")
    @Size(max = 50)
    private String tipo;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 500)
    private String descripcion;

    @Size(max = 500)
    private String archivoUrl;

    private String estado;

    private UUID aprobadoPorId;
    private String aprobadoPorNombre;
    private LocalDateTime fechaAprobacion;
    private String motivoRechazo;

    private Boolean activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}