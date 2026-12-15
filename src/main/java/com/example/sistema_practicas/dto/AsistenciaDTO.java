package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Data
public class AsistenciaDTO {

    private UUID id;

    @NotNull(message = "El ID del practicante es obligatorio")
    private UUID practicanteId;

    private String practicanteNombre;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private Integer minutosTrabajados;

    @NotBlank(message = "El estado es obligatorio")
    private String estado;
    private String observacion;
    private String registradoPorNombre;
}