package com.example.sistema_practicas.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ArchivoDTO {
    private UUID id;
    private String nombre;
    private String archivoUrl;
    private String tipo;
    private String subidoPorNombre;
    private LocalDateTime createdAt;
}