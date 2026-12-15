package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class EvaluacionDTO {

    private UUID id;

    @NotNull(message = "El practicante es obligatorio")
    private UUID practicanteId;
    private String practicanteNombre;
    private UUID evaluadorId;
    private String evaluadorNombre;

    @NotNull(message = "El periodo es obligatorio")
    private UUID periodoId;
    private String periodoNombre;
    private Boolean periodoActivo;

    @Size(max = 1000)
    private String comentario;

    private LocalDateTime fechaEvaluacion;

    private String estado;

    private Boolean activo;

    private Integer cantidadNotas;
    private BigDecimal promedio;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}