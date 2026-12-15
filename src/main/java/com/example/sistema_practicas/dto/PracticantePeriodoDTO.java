package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class PracticantePeriodoDTO {

    private UUID id;

    @NotNull(message = "El practicante es obligatorio")
    private UUID practicanteId;
    private String practicanteNombre;

    @NotNull(message = "El periodo es obligatorio")
    private UUID periodoId;
    private String periodoNombre;

    private LocalDateTime createdAt;
}