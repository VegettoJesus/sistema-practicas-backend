package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.FeriadoDTO;
import com.example.sistema_practicas.entity.Feriado;
import com.example.sistema_practicas.repository.FeriadoRepository;
import com.example.sistema_practicas.service.FeriadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class FeriadoServiceImpl implements FeriadoService {

    private final FeriadoRepository feriadoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<FeriadoDTO> listarTodos() {
        return feriadoRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeriadoDTO> listarActivos() {
        return feriadoRepository.findAll().stream()
                .filter(Feriado::getActivo)
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FeriadoDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public FeriadoDTO crear(FeriadoDTO dto) {
        validarFechasYRecurrencia(dto);

        String nombre = dto.getNombre().trim();
        if (feriadoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un feriado con el nombre: " + nombre);
        }

        Feriado feriado = new Feriado();
        mapearDatos(feriado, dto);

        return convertirADTO(feriadoRepository.save(feriado));
    }

    @Override
    public FeriadoDTO actualizar(UUID id, FeriadoDTO dto) {
        Feriado feriado = buscarPorId(id);
        validarFechasYRecurrencia(dto);

        String nuevoNombre = dto.getNombre().trim();
        if (!feriado.getNombre().equalsIgnoreCase(nuevoNombre)
                && feriadoRepository.existsByNombreIgnoreCase(nuevoNombre)) {
            throw new IllegalArgumentException("Ya existe otro feriado con el nombre: " + nuevoNombre);
        }

        mapearDatos(feriado, dto);

        return convertirADTO(feriadoRepository.save(feriado));
    }

    @Override
    public void eliminar(UUID id) {
        Feriado feriado = buscarPorId(id);
        feriado.setActivo(false);
        feriadoRepository.save(feriado);
    }

    private void validarFechasYRecurrencia(FeriadoDTO dto) {
        if (Boolean.TRUE.equals(dto.getRecurrente())) {
            if (dto.getMes() == null || dto.getDia() == null) {
                throw new IllegalArgumentException("Para un feriado recurrente, el mes y el día son obligatorios");
            }
        } else {
            if (dto.getFecha() == null) {
                throw new IllegalArgumentException("Para un feriado no recurrente, la fecha exacta es obligatoria");
            }
        }

        if (dto.getHoraInicio() != null && dto.getHoraFin() != null) {
            if (dto.getHoraInicio().isAfter(dto.getHoraFin())) {
                throw new IllegalArgumentException("La hora de inicio no puede ser posterior a la hora de fin");
            }
        }
    }

    private void mapearDatos(Feriado feriado, FeriadoDTO dto) {
        feriado.setNombre(dto.getNombre().trim());
        feriado.setTipo(dto.getTipo() != null ? dto.getTipo().trim().toUpperCase() : null);
        feriado.setRecurrente(dto.getRecurrente());
        feriado.setHoraInicio(dto.getHoraInicio());
        feriado.setHoraFin(dto.getHoraFin());

        if (dto.getActivo() != null) {
            feriado.setActivo(dto.getActivo());
        }

        if (Boolean.TRUE.equals(dto.getRecurrente())) {
            feriado.setMes(dto.getMes());
            feriado.setDia(dto.getDia());
            feriado.setFecha(null);
        } else {
            feriado.setFecha(dto.getFecha());
            feriado.setMes(dto.getFecha().getMonthValue());
            feriado.setDia(dto.getFecha().getDayOfMonth());
        }
    }

    private Feriado buscarPorId(UUID id) {
        return feriadoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Feriado no encontrado con ID: " + id));
    }

    private FeriadoDTO convertirADTO(Feriado feriado) {
        FeriadoDTO dto = new FeriadoDTO();
        dto.setId(feriado.getId());
        dto.setFecha(feriado.getFecha());
        dto.setMes(feriado.getMes());
        dto.setDia(feriado.getDia());
        dto.setNombre(feriado.getNombre());
        dto.setTipo(feriado.getTipo());
        dto.setRecurrente(feriado.getRecurrente());
        dto.setActivo(feriado.getActivo());
        dto.setHoraInicio(feriado.getHoraInicio());
        dto.setHoraFin(feriado.getHoraFin());
        dto.setCreatedAt(feriado.getCreatedAt());
        return dto;
    }
}