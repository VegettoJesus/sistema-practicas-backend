package com.example.sistema_practicas.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AsistenciaPreviewDTO {
    private int totalRegistros;
    private int presentes;
    private int tardes;
    private int justificados;
    private int faltas;
    private BigDecimal notaCalculada;
}