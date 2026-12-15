package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CarreraDTO {

    private UUID id;

    @NotBlank(message = "El nombre de la carrera es obligatorio")
    @Size(max = 150)
    private String nombre;

    private Boolean activo;

    private LocalDateTime createdAt;
}