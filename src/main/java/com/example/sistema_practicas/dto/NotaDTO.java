package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class NotaDTO {

    private UUID id;

    @NotNull(message = "La evaluación es obligatoria")
    private UUID evaluacionId;

    @NotNull(message = "El criterio es obligatorio")
    private UUID criterioId;
    private String criterioNombre;
    private BigDecimal criterioPeso;

    @NotNull(message = "El puntaje es obligatorio")
    @DecimalMin(value = "0.00", message = "El puntaje no puede ser negativo")
    private BigDecimal puntaje;

    private BigDecimal pesoAplicado;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}