package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class DocumentoPracticanteDTO {

    private UUID id;

    @NotNull(message = "El ID del practicante es obligatorio")
    private UUID practicanteId;
    private String practicanteNombre;

    @NotNull(message = "El ID del tipo de documento es obligatorio")
    private UUID tipoDocumentoId;
    private String tipoDocumentoNombre;

    @NotBlank(message = "El nombre del archivo es obligatorio")
    @Size(max = 150)
    private String nombre;

    @NotBlank(message = "La URL del archivo es obligatoria")
    @Size(max = 500)
    private String archivoUrl;

    private String subidoPorNombre;
    private LocalDateTime fechaSubida;

    private Boolean requiereAprobacion;

    private String estadoAprobacion;
    private String aprobadoPorNombre;
    private LocalDateTime fechaAprobacion;
    private String comentarioAprobacion;

    private Boolean activo;
}