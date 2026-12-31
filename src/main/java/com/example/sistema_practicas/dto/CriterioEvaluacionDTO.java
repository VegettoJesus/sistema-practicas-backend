package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CriterioEvaluacionDTO {

    private UUID id;

    @NotBlank(message = "El nombre del criterio es obligatorio")
    @Size(max = 150)
    private String nombre;

    @Size(max = 250)
    private String descripcion;

    @DecimalMin(value = "0.01", message = "El peso debe ser mayor a 0")
    @DecimalMax(value = "100.00", message = "El peso no puede superar 100")
    private BigDecimal peso;

    private UUID areaId;
    private UUID parentId;

    private String areaNombre;
    private String parentNombre;

    private Boolean activo;

    private String autoFillSource;

    private LocalDateTime createdAt;
}