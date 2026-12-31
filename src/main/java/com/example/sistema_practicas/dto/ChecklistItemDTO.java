package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ChecklistItemDTO {
    private UUID id;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 300)
    private String descripcion;

    private Boolean completado;
    private Integer orden;
    private LocalDateTime completadoAt;
}