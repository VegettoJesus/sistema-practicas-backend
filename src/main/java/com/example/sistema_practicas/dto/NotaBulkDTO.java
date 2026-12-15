package com.example.sistema_practicas.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class NotaBulkDTO {

    @NotNull(message = "La evaluación es obligatoria")
    private UUID evaluacionId;

    @NotNull(message = "Debe enviar al menos una nota")
    @Valid
    private List<NotaItemDTO> items;

    @Data
    public static class NotaItemDTO {
        @NotNull private UUID criterioId;
        @NotNull private java.math.BigDecimal puntaje;
    }
}