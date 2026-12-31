package com.example.sistema_practicas.dto;

import java.math.BigDecimal;

public record ResumenPracticanteDTO(
        BigDecimal totalHoras,
        int diasPeriodo,
        int diasCompletados,
        int diasRestantes,
        int faltas,
        BigDecimal horasObjetivo,
        BigDecimal horasPendientes
) {}