package com.example.sistema_practicas.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginPracticanteRequest(
        @NotBlank(message = "El código de alumno es obligatorio")
        @Size(min = 3, max = 20, message = "Código inválido")
        String codigoAlumno,

        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {}