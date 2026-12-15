package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.PracticantePeriodoDTO;
import com.example.sistema_practicas.entity.Periodo;
import com.example.sistema_practicas.entity.Practicante;
import com.example.sistema_practicas.entity.PracticantePeriodo;
import com.example.sistema_practicas.repository.PeriodoRepository;
import com.example.sistema_practicas.repository.PracticantePeriodoRepository;
import com.example.sistema_practicas.repository.PracticanteRepository;
import com.example.sistema_practicas.service.PracticantePeriodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PracticantePeriodoServiceImpl implements PracticantePeriodoService {

    private final PracticantePeriodoRepository practicantePeriodoRepository;
    private final PracticanteRepository practicanteRepository;
    private final PeriodoRepository periodoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PracticantePeriodoDTO> listarTodos() {
        return practicantePeriodoRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PracticantePeriodoDTO> listarPorPracticante(UUID practicanteId) {
        if (!practicanteRepository.existsById(practicanteId)) {
            throw new IllegalArgumentException("Practicante no encontrado con ID: " + practicanteId);
        }
        return practicantePeriodoRepository.findByPracticanteId(practicanteId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PracticantePeriodoDTO> listarPorPeriodo(UUID periodoId) {
        if (!periodoRepository.existsById(periodoId)) {
            throw new IllegalArgumentException("Periodo no encontrado con ID: " + periodoId);
        }
        return practicantePeriodoRepository.findByPeriodoId(periodoId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PracticantePeriodoDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public PracticantePeriodoDTO asignar(PracticantePeriodoDTO dto) {
        UUID practicanteId = dto.getPracticanteId();
        UUID periodoId = dto.getPeriodoId();

        if (practicantePeriodoRepository.existsByPracticanteIdAndPeriodoId(practicanteId, periodoId)) {
            throw new IllegalArgumentException(
                    "El practicante ya está asignado a este periodo");
        }

        Practicante practicante = practicanteRepository.findById(practicanteId)
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        Periodo periodo = periodoRepository.findById(periodoId)
                .orElseThrow(() -> new IllegalArgumentException("Periodo no encontrado"));

        if (Boolean.FALSE.equals(periodo.getActivo())) {
            throw new IllegalArgumentException("No se puede asignar un periodo inactivo");
        }

        PracticantePeriodo pp = new PracticantePeriodo();
        pp.setPracticante(practicante);
        pp.setPeriodo(periodo);

        return convertirADTO(practicantePeriodoRepository.save(pp));
    }

    @Override
    public void desasignar(UUID id) {
        PracticantePeriodo pp = buscarPorId(id);
        practicantePeriodoRepository.delete(pp);
    }

    @Override
    public void desasignarPorPar(UUID practicanteId, UUID periodoId) {
        PracticantePeriodo pp = practicantePeriodoRepository
                .findByPracticanteIdAndPeriodoId(practicanteId, periodoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe asignación para ese practicante y periodo"));
        practicantePeriodoRepository.delete(pp);
    }

    private PracticantePeriodo buscarPorId(UUID id) {
        return practicantePeriodoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Asignación practicante-periodo no encontrada con ID: " + id));
    }

    private PracticantePeriodoDTO convertirADTO(PracticantePeriodo pp) {
        PracticantePeriodoDTO dto = new PracticantePeriodoDTO();
        dto.setId(pp.getId());
        dto.setCreatedAt(pp.getCreatedAt());

        if (pp.getPracticante() != null) {
            dto.setPracticanteId(pp.getPracticante().getId());
            if (pp.getPracticante().getUsuario() != null) {
                dto.setPracticanteNombre(
                        pp.getPracticante().getUsuario().getNombre() + " " +
                                pp.getPracticante().getUsuario().getApellido());
            }
        }

        if (pp.getPeriodo() != null) {
            dto.setPeriodoId(pp.getPeriodo().getId());
            dto.setPeriodoNombre(pp.getPeriodo().getNombre());
        }

        return dto;
    }
}