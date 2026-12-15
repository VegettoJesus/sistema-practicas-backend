package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
public class FeriadoDTO {

    private UUID id;

    private LocalDate fecha;

    @Min(value = 1, message = "El mes debe estar entre 1 y 12")
    @Max(value = 12, message = "El mes debe estar entre 1 y 12")
    private Integer mes;

    @Min(value = 1, message = "El día debe estar entre 1 y 31")
    @Max(value = 31, message = "El día debe estar entre 1 y 31")
    private Integer dia;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150)
    private String nombre;

    @Size(max = 50)
    private String tipo;

    @NotNull(message = "Debe indicar si el feriado es recurrente o no")
    private Boolean recurrente;

    private Boolean activo;

    private LocalTime horaInicio;

    private LocalTime horaFin;

    private LocalDateTime createdAt;
}