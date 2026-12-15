package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
public class HorarioDTO {

    private UUID id;

    @NotNull(message = "El practicante es obligatorio")
    private UUID practicanteId;
    private String practicanteNombre;

    @NotNull(message = "El día de la semana es obligatorio")
    @Min(value = 1, message = "El día debe estar entre 1 (Lunes) y 7 (Domingo)")
    @Max(value = 7, message = "El día debe estar entre 1 (Lunes) y 7 (Domingo)")
    private Integer diaSemana;

    @NotNull(message = "La hora de inicio es obligatoria")
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin es obligatoria")
    private LocalTime horaFin;

    @NotNull(message = "La fecha de vigencia desde es obligatoria")
    private LocalDate vigenteDesde;

    /** null = vigencia abierta */
    private LocalDate vigenteHasta;

    private Boolean activo;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}