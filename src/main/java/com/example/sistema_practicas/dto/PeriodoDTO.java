package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class PeriodoDTO {

    private UUID id;

    @NotBlank(message = "El nombre del periodo es obligatorio")
    @Size(max = 100)
    private String nombre;

    @NotBlank(message = "El tipo de periodo es obligatorio")
    @Size(max = 50)
    private String tipo;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de fin es obligatoria")
    private LocalDate fechaFin;

    private Boolean activo;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}