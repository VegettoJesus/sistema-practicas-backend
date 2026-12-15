package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.AsistenciaHistorialDTO;
import com.example.sistema_practicas.entity.AsistenciaHistorial;
import com.example.sistema_practicas.repository.AsistenciaHistorialRepository;
import com.example.sistema_practicas.service.AsistenciaHistorialService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AsistenciaHistorialServiceImpl implements AsistenciaHistorialService {

    private final AsistenciaHistorialRepository historialRepository;

    @Override
    public List<AsistenciaHistorialDTO> listarPorAsistencia(UUID asistenciaId) {
        return historialRepository.findByAsistenciaIdOrderByFechaDesc(asistenciaId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    private AsistenciaHistorialDTO convertirADTO(AsistenciaHistorial historial) {
        AsistenciaHistorialDTO dto = new AsistenciaHistorialDTO();
        dto.setId(historial.getId());
        dto.setCampoModificado(historial.getCampoModificado());
        dto.setValorAnterior(historial.getValorAnterior());
        dto.setValorNuevo(historial.getValorNuevo());
        dto.setFecha(historial.getFecha());

        if (historial.getAsistencia() != null) {
            dto.setAsistenciaId(historial.getAsistencia().getId());
        }

        if (historial.getModificadoPor() != null) {
            dto.setModificadoPorId(historial.getModificadoPor().getId());
            dto.setModificadoPorNombre(historial.getModificadoPor().getNombre() + " " +
                    historial.getModificadoPor().getApellido());
        }

        return dto;
    }
}