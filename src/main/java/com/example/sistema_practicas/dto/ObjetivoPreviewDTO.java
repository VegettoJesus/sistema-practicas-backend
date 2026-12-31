package com.example.sistema_practicas.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
public class ObjetivoPreviewDTO {
    private Integer cantidad;
    private BigDecimal promedio;
    private List<Item> objetivos;

    @Data
    public static class Item {
        private UUID id;
        private String titulo;
        private LocalDate fechaLimite;
        private BigDecimal calificacion;
        private String estado;
    }
}