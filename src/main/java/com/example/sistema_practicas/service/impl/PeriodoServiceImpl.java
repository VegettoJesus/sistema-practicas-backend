package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.PeriodoDTO;
import com.example.sistema_practicas.entity.Periodo;
import com.example.sistema_practicas.repository.PeriodoRepository;
import com.example.sistema_practicas.service.PeriodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PeriodoServiceImpl implements PeriodoService {

    private final PeriodoRepository periodoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PeriodoDTO> listarTodos() {
        return periodoRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PeriodoDTO> listarActivos() {
        return periodoRepository.findByActivoTrue().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PeriodoDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PeriodoDTO obtenerActual() {
        return periodoRepository.findActivoPorFecha(LocalDate.now())
                .map(this::convertirADTO)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No hay un periodo activo para la fecha actual"));
    }

    @Override
    public PeriodoDTO crear(PeriodoDTO dto) {
        String nombre = dto.getNombre().trim();

        if (periodoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un periodo con el nombre: " + nombre);
        }

        validarFechas(dto);

        Periodo periodo = new Periodo();
        mapearDatos(periodo, dto);

        return convertirADTO(periodoRepository.save(periodo));
    }

    @Override
    public PeriodoDTO actualizar(UUID id, PeriodoDTO dto) {
        Periodo periodo = buscarPorId(id);
        String nuevoNombre = dto.getNombre().trim();

        if (!periodo.getNombre().equalsIgnoreCase(nuevoNombre)
                && periodoRepository.existsByNombreIgnoreCase(nuevoNombre)) {
            throw new IllegalArgumentException("Ya existe otro periodo con el nombre: " + nuevoNombre);
        }

        validarFechas(dto);
        mapearDatos(periodo, dto);

        return convertirADTO(periodoRepository.save(periodo));
    }

    @Override
    public void eliminar(UUID id) {
        Periodo periodo = buscarPorId(id);
        periodo.setActivo(false);
        periodoRepository.save(periodo);
    }

    private void validarFechas(PeriodoDTO dto) {
        if (dto.getFechaInicio() == null || dto.getFechaFin() == null) {
            throw new IllegalArgumentException("Las fechas de inicio y fin son obligatorias");
        }
        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }
    }

    private void mapearDatos(Periodo periodo, PeriodoDTO dto) {
        periodo.setNombre(dto.getNombre().trim());
        periodo.setTipo(dto.getTipo().trim().toUpperCase());
        periodo.setFechaInicio(dto.getFechaInicio());
        periodo.setFechaFin(dto.getFechaFin());

        if (dto.getActivo() != null) {
            periodo.setActivo(dto.getActivo());
        }
    }

    private Periodo buscarPorId(UUID id) {
        return periodoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Periodo no encontrado con ID: " + id));
    }

    private PeriodoDTO convertirADTO(Periodo periodo) {
        PeriodoDTO dto = new PeriodoDTO();
        dto.setId(periodo.getId());
        dto.setNombre(periodo.getNombre());
        dto.setTipo(periodo.getTipo());
        dto.setFechaInicio(periodo.getFechaInicio());
        dto.setFechaFin(periodo.getFechaFin());
        dto.setActivo(periodo.getActivo());
        dto.setCreatedAt(periodo.getCreatedAt());
        dto.setUpdatedAt(periodo.getUpdatedAt());
        return dto;
    }
}