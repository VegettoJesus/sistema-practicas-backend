package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.CarreraDTO;

import java.util.List;
import java.util.UUID;

public interface CarreraService {

    List<CarreraDTO> listarTodas();

    List<CarreraDTO> listarActivas();

    CarreraDTO obtenerPorId(UUID id);

    CarreraDTO crear(CarreraDTO dto);

    CarreraDTO actualizar(UUID id, CarreraDTO dto);

    void eliminar(UUID id);
}