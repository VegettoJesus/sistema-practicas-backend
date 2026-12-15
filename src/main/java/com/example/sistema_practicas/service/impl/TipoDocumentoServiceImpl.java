package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.TipoDocumentoDTO;
import com.example.sistema_practicas.entity.TipoDocumento;
import com.example.sistema_practicas.repository.TipoDocumentoRepository;
import com.example.sistema_practicas.service.TipoDocumentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TipoDocumentoServiceImpl implements TipoDocumentoService {

    private final TipoDocumentoRepository tipoDocumentoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TipoDocumentoDTO> listarTodos() {
        return tipoDocumentoRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoDocumentoDTO> listarActivos() {
        return tipoDocumentoRepository.findAll().stream()
                .filter(TipoDocumento::getActivo)
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TipoDocumentoDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public TipoDocumentoDTO crear(TipoDocumentoDTO dto) {
        String nombre = dto.getNombre().trim();

        if (tipoDocumentoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un tipo de documento con el nombre: " + nombre);
        }

        TipoDocumento tipoDocumento = new TipoDocumento();
        tipoDocumento.setNombre(nombre);
        tipoDocumento.setDescripcion(limpiarTexto(dto.getDescripcion()));

        // Valores por defecto seguros si el frontend no los envía
        tipoDocumento.setRequiereAprobacion(dto.getRequiereAprobacion() != null ? dto.getRequiereAprobacion() : false);
        tipoDocumento.setObligatorio(dto.getObligatorio() != null ? dto.getObligatorio() : false);
        tipoDocumento.setActivo(dto.getActivo() != null ? dto.getActivo() : true);

        return convertirADTO(tipoDocumentoRepository.save(tipoDocumento));
    }

    @Override
    public TipoDocumentoDTO actualizar(UUID id, TipoDocumentoDTO dto) {
        TipoDocumento tipoDocumento = buscarPorId(id);
        String nuevoNombre = dto.getNombre().trim();

        if (!tipoDocumento.getNombre().equalsIgnoreCase(nuevoNombre)
                && tipoDocumentoRepository.existsByNombreIgnoreCase(nuevoNombre)) {
            throw new IllegalArgumentException("Ya existe otro tipo de documento con el nombre: " + nuevoNombre);
        }

        tipoDocumento.setNombre(nuevoNombre);
        tipoDocumento.setDescripcion(limpiarTexto(dto.getDescripcion()));

        if (dto.getRequiereAprobacion() != null) {
            tipoDocumento.setRequiereAprobacion(dto.getRequiereAprobacion());
        }
        if (dto.getObligatorio() != null) {
            tipoDocumento.setObligatorio(dto.getObligatorio());
        }
        if (dto.getActivo() != null) {
            tipoDocumento.setActivo(dto.getActivo());
        }

        return convertirADTO(tipoDocumentoRepository.save(tipoDocumento));
    }

    @Override
    public void eliminar(UUID id) {
        TipoDocumento tipoDocumento = buscarPorId(id);
        tipoDocumento.setActivo(false);
        tipoDocumentoRepository.save(tipoDocumento);
    }

    private TipoDocumento buscarPorId(UUID id) {
        return tipoDocumentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de documento no encontrado con ID: " + id));
    }

    private String limpiarTexto(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private TipoDocumentoDTO convertirADTO(TipoDocumento tipoDocumento) {
        TipoDocumentoDTO dto = new TipoDocumentoDTO();
        dto.setId(tipoDocumento.getId());
        dto.setNombre(tipoDocumento.getNombre());
        dto.setDescripcion(tipoDocumento.getDescripcion());
        dto.setRequiereAprobacion(tipoDocumento.getRequiereAprobacion());
        dto.setObligatorio(tipoDocumento.getObligatorio());
        dto.setActivo(tipoDocumento.getActivo());
        dto.setCreatedAt(tipoDocumento.getCreatedAt());
        return dto;
    }
}