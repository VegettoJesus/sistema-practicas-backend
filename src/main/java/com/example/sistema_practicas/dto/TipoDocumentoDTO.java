package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TipoDocumentoDTO {

    private UUID id;

    @NotBlank(message = "El nombre del documento es obligatorio")
    @Size(max = 100)
    private String nombre;

    @Size(max = 250)
    private String descripcion;
    private Boolean requiereAprobacion;
    private Boolean obligatorio;
    private Boolean activo;

    private LocalDateTime createdAt;
}