package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class PracticanteDTO {

    private UUID id;

    @NotNull(message = "El usuario es obligatorio")
    private UUID usuarioId;
    private String nombreCompleto;

    private UUID supervisorId;
    private String supervisorNombre;

    private UUID universidadId;
    private String universidadNombre;

    private UUID institutoId;
    private String institutoNombre;

    private UUID carreraId;
    private String carreraNombre;

    private String codigoUniversitario;
    private String ciclo;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado;
    private String periodicidadEvaluacion;

    private String contactoEmergenciaNombre;
    private String contactoEmergenciaTelefono;
    private String contactoEmergenciaParentesco;

    private String codigoAlumno;
    private String tipoPractica;

    private UUID areaId;
    private String areaNombre;
}