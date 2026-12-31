package com.example.sistema_practicas.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class ObjetivoDTO {
    private UUID id;
    private String titulo;
    private String descripcion;

    private UUID practicanteId;
    private String practicanteNombre;

    private UUID supervisorId;
    private String supervisorNombre;

    private String estado;
    private BigDecimal calificacion;

    private LocalDate fechaInicio;
    private LocalDate fechaLimite;
    private LocalDateTime fechaCompletado;

    private Integer porcentajeAvance;
    private Integer totalChecklist;
    private Integer checklistCompletados;

    private Boolean activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<ChecklistItemDTO> checklist;
    private List<ArchivoDTO> archivos;
    private List<ComentarioDTO> comentarios;
}