package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.UsuarioDTO;

import java.util.List;
import java.util.UUID;

public interface UsuarioService {

    List<UsuarioDTO> listarTodos();

    UsuarioDTO obtenerPorId(UUID id);

    UsuarioDTO crear(UsuarioDTO usuarioDTO);

    UsuarioDTO actualizar(UUID id, UsuarioDTO usuarioDTO);

    void eliminar(UUID id);
}