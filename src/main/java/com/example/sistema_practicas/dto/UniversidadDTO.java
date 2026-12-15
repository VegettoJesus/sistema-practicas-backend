package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class UniversidadDTO {

    private UUID id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150)
    private String nombre;

    @Size(max = 20)
    private String siglas;

    @Size(max = 50)
    private String gestion;

    private Boolean activo;

    private LocalDateTime createdAt;
}