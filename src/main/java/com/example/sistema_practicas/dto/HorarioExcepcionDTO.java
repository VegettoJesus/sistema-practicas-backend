package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
public class HorarioExcepcionDTO {

    private UUID id;

    @NotNull(message = "El practicante es obligatorio")
    private UUID practicanteId;
    private String practicanteNombre;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    /** Nulo si el tipo es LIBRE/PERMISO/VACACIONES */
    private LocalTime horaInicio;

    /** Nulo si el tipo es LIBRE/PERMISO/VACACIONES */
    private LocalTime horaFin;

    @NotBlank(message = "El tipo es obligatorio")
    @Size(max = 50)
    private String tipo;

    @Size(max = 250)
    private String motivo;

    private UUID registradoPorId;
    private String registradoPorNombre;

    private Boolean activo;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}