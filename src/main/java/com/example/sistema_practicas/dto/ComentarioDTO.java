package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ComentarioDTO {
    private UUID id;

    @NotBlank(message = "El comentario no puede estar vacío")
    @Size(max = 1000)
    private String contenido;

    private UUID autorId;
    private String autorNombre;
    private String autorRol;
    private LocalDateTime createdAt;
}