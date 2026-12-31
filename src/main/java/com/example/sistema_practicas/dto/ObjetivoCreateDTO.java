package com.example.sistema_practicas.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
public class ObjetivoCreateDTO {

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 200)
    private String titulo;

    @Size(max = 2000)
    private String descripcion;

    @NotNull(message = "El practicante es obligatorio")
    private UUID practicanteId;
    private UUID supervisorId;

    private LocalDate fechaInicio;
    private LocalDate fechaLimite;

    @Valid
    private List<ChecklistItemDTO> checklist;
}