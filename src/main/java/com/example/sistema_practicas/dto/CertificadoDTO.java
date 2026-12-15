package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CertificadoDTO {

    private UUID id;

    @NotNull(message = "El ID del practicante es obligatorio")
    private UUID practicanteId;
    private String practicanteNombre;

    @NotNull(message = "El ID del área es obligatorio")
    private UUID areaId;
    private String areaNombre;

    @NotNull(message = "El ID del jefe es obligatorio")
    private UUID jefeId;
    private String jefeNombre;
    private BigDecimal promedioFinal;
    private Integer horasTotales;

    private LocalDate fechaEmision;

    private String emitidoPorNombre;

    private Boolean activo;
    private LocalDateTime createdAt;
}