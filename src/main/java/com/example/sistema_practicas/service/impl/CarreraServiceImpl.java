package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.CarreraDTO;
import com.example.sistema_practicas.entity.Carrera;
import com.example.sistema_practicas.repository.CarreraRepository;
import com.example.sistema_practicas.service.CarreraService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CarreraServiceImpl implements CarreraService {

    private final CarreraRepository carreraRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CarreraDTO> listarTodas() {
        return carreraRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarreraDTO> listarActivas() {
        return carreraRepository.findAll().stream()
                .filter(Carrera::getActivo)
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CarreraDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public CarreraDTO crear(CarreraDTO dto) {
        String nombre = dto.getNombre().trim();

        if (carreraRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe una carrera con el nombre: " + nombre);
        }

        Carrera carrera = new Carrera();
        carrera.setNombre(nombre);
        carrera.setActivo(dto.getActivo() != null ? dto.getActivo() : true);

        return convertirADTO(carreraRepository.save(carrera));
    }

    @Override
    public CarreraDTO actualizar(UUID id, CarreraDTO dto) {
        Carrera carrera = buscarPorId(id);
        String nuevoNombre = dto.getNombre().trim();

        if (!carrera.getNombre().equalsIgnoreCase(nuevoNombre)
                && carreraRepository.existsByNombreIgnoreCase(nuevoNombre)) {
            throw new IllegalArgumentException("Ya existe otra carrera con el nombre: " + nuevoNombre);
        }

        carrera.setNombre(nuevoNombre);

        if (dto.getActivo() != null) {
            carrera.setActivo(dto.getActivo());
        }

        return convertirADTO(carreraRepository.save(carrera));
    }

    @Override
    public void eliminar(UUID id) {
        Carrera carrera = buscarPorId(id);
        carrera.setActivo(false);
        carreraRepository.save(carrera);
    }

    private Carrera buscarPorId(UUID id) {
        return carreraRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Carrera no encontrada con ID: " + id));
    }

    private CarreraDTO convertirADTO(Carrera carrera) {
        CarreraDTO dto = new CarreraDTO();
        dto.setId(carrera.getId());
        dto.setNombre(carrera.getNombre());
        dto.setActivo(carrera.getActivo());
        dto.setCreatedAt(carrera.getCreatedAt());
        return dto;
    }
}