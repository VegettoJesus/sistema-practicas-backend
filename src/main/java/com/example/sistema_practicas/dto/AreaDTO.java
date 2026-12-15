package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AreaDTO {

    private UUID id;

    @NotBlank(message = "El nombre del área es obligatorio")
    @Size(max = 100)
    private String nombre;

    @Size(max = 250)
    private String descripcion;

    private UUID encargadoId;

    private String encargadoNombre;

    private Boolean activo;

    private LocalDateTime createdAt;
}