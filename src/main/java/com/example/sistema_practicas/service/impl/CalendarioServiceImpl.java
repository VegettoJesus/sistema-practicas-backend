package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.CalendarioDTO;
import com.example.sistema_practicas.entity.Calendario;
import com.example.sistema_practicas.entity.Feriado;
import com.example.sistema_practicas.repository.CalendarioRepository;
import com.example.sistema_practicas.repository.FeriadoRepository;
import com.example.sistema_practicas.service.CalendarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CalendarioServiceImpl implements CalendarioService {

    private final CalendarioRepository calendarioRepository;
    private final FeriadoRepository feriadoRepository; // Para buscar el feriado asociado

    @Override
    @Transactional(readOnly = true)
    public List<CalendarioDTO> listarTodos() {
        return calendarioRepository.findAll().stream()
                .sorted((a, b) -> a.getFecha().compareTo(b.getFecha()))
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CalendarioDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public CalendarioDTO crear(CalendarioDTO dto) {
        if (calendarioRepository.existsByFecha(dto.getFecha())) {
            throw new IllegalArgumentException("Ya existe un registro en el calendario para la fecha: " + dto.getFecha());
        }

        Calendario calendario = new Calendario();
        calendario.setFecha(dto.getFecha());
        calendario.setTipoDia(dto.getTipoDia().trim().toUpperCase());
        calendario.setNombre(dto.getNombre().trim());

        if (dto.getFeriadoId() != null) {
            Feriado feriado = feriadoRepository.findById(dto.getFeriadoId())
                    .orElseThrow(() -> new IllegalArgumentException("Feriado no encontrado"));
            calendario.setFeriado(feriado);
        }

        return convertirADTO(calendarioRepository.save(calendario));
    }

    @Override
    public CalendarioDTO actualizar(UUID id, CalendarioDTO dto) {
        Calendario calendario = buscarPorId(id);

        if (!calendario.getFecha().equals(dto.getFecha())
                && calendarioRepository.existsByFecha(dto.getFecha())) {
            throw new IllegalArgumentException("Ya existe otro registro en el calendario para la fecha: " + dto.getFecha());
        }

        calendario.setFecha(dto.getFecha());
        calendario.setTipoDia(dto.getTipoDia().trim().toUpperCase());
        calendario.setNombre(dto.getNombre().trim());

        if (dto.getFeriadoId() != null) {
            Feriado feriado = feriadoRepository.findById(dto.getFeriadoId())
                    .orElseThrow(() -> new IllegalArgumentException("Feriado no encontrado"));
            calendario.setFeriado(feriado);
        } else {
            calendario.setFeriado(null);
        }

        return convertirADTO(calendarioRepository.save(calendario));
    }

    @Override
    public void eliminar(UUID id) {
        Calendario calendario = buscarPorId(id);
        calendarioRepository.delete(calendario);
    }


    private Calendario buscarPorId(UUID id) {
        return calendarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Registro de calendario no encontrado con ID: " + id));
    }

    private CalendarioDTO convertirADTO(Calendario calendario) {
        CalendarioDTO dto = new CalendarioDTO();
        dto.setId(calendario.getId());
        dto.setFecha(calendario.getFecha());
        dto.setTipoDia(calendario.getTipoDia());
        dto.setNombre(calendario.getNombre());
        dto.setCreatedAt(calendario.getCreatedAt());

        if (calendario.getFeriado() != null) {
            dto.setFeriadoId(calendario.getFeriado().getId());
            dto.setFeriadoNombre(calendario.getFeriado().getNombre());
        }

        return dto;
    }
}