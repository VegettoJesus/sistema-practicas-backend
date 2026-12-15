package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class RolDTO {

    private UUID id;

    @NotBlank
    @Size(min = 3, max = 50)
    private String nombre;

    @Size(max = 200)
    private String descripcion;
    private LocalDateTime createdAt;
    private Boolean protegido;
}