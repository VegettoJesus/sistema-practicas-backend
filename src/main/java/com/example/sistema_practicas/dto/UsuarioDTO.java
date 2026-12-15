package com.example.sistema_practicas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class UsuarioDTO {

    private UUID id;

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @NotBlank
    @Size(max = 100)
    private String apellido;

    @NotBlank
    @Email
    @Size(max = 150)
    private String email;

    @Size(max = 30)
    private String numeroDocumento;

    @Size(max = 30)
    private String telefono;

    @Size(max = 20)
    private String genero;

    private Boolean activo;

    private String password;

    private UUID areaId;
    private String areaNombre;

    private List<String> roles;
}