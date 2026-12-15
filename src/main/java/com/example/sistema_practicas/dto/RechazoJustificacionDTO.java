package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RechazoJustificacionDTO {

    @NotBlank(message = "El motivo del rechazo es obligatorio")
    @Size(max = 500)
    private String motivo;
}