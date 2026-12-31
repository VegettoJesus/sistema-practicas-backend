package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CalificarObjetivoDTO {

    @NotNull
    @DecimalMin(value = "0.00")
    @DecimalMax(value = "20.00")
    private BigDecimal calificacion;

    private String estado;
}