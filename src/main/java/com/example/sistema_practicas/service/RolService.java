package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.RolDTO;

import java.util.List;
import java.util.UUID;

public interface RolService {

    List<RolDTO> listarTodos();

    List<RolDTO> listarRolesStaff();

    RolDTO obtenerPorId(UUID id);

    RolDTO crear(RolDTO dto);

    RolDTO actualizar(UUID id, RolDTO dto);

    void eliminar(UUID id);
}