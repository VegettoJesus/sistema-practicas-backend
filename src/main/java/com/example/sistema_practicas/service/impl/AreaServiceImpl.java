package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.AreaDTO;
import com.example.sistema_practicas.entity.Area;
import com.example.sistema_practicas.entity.Usuario;
import com.example.sistema_practicas.repository.AreaRepository;
import com.example.sistema_practicas.repository.UsuarioRepository;
import com.example.sistema_practicas.service.AreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AreaServiceImpl implements AreaService {

    private final AreaRepository areaRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AreaDTO> listarTodas() {
        return areaRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AreaDTO> listarActivas() {
        return areaRepository.findAll().stream()
                .filter(Area::getActivo)
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AreaDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public AreaDTO crear(AreaDTO dto) {
        String nombre = dto.getNombre().trim();

        if (areaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un área con el nombre: " + nombre);
        }

        Area area = new Area();
        area.setNombre(nombre);
        area.setDescripcion(limpiarTexto(dto.getDescripcion()));
        area.setActivo(dto.getActivo() != null ? dto.getActivo() : true);

        if (dto.getEncargadoId() != null) {
            Usuario encargado = usuarioRepository.findById(dto.getEncargadoId())
                    .orElseThrow(() -> new IllegalArgumentException("El usuario encargado no existe"));
            area.setEncargado(encargado);
        }

        return convertirADTO(areaRepository.save(area));
    }

    @Override
    public AreaDTO actualizar(UUID id, AreaDTO dto) {
        Area area = buscarPorId(id);
        String nuevoNombre = dto.getNombre().trim();

        if (!area.getNombre().equalsIgnoreCase(nuevoNombre)
                && areaRepository.existsByNombreIgnoreCase(nuevoNombre)) {
            throw new IllegalArgumentException("Ya existe otra área con el nombre: " + nuevoNombre);
        }

        area.setNombre(nuevoNombre);
        area.setDescripcion(limpiarTexto(dto.getDescripcion()));

        if (dto.getActivo() != null) {
            area.setActivo(dto.getActivo());
        }

        if (dto.getEncargadoId() != null) {
            Usuario encargado = usuarioRepository.findById(dto.getEncargadoId())
                    .orElseThrow(() -> new IllegalArgumentException("El usuario encargado no existe"));
            area.setEncargado(encargado);
        } else {
            area.setEncargado(null);
        }

        return convertirADTO(areaRepository.save(area));
    }

    @Override
    public void eliminar(UUID id) {
        Area area = buscarPorId(id);
        // Baja lógica
        area.setActivo(false);
        areaRepository.save(area);
    }

    // --- Helpers ---

    private Area buscarPorId(UUID id) {
        return areaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Área no encontrada con ID: " + id));
    }

    private String limpiarTexto(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private AreaDTO convertirADTO(Area area) {
        AreaDTO dto = new AreaDTO();
        dto.setId(area.getId());
        dto.setNombre(area.getNombre());
        dto.setDescripcion(area.getDescripcion());
        dto.setActivo(area.getActivo());
        dto.setCreatedAt(area.getCreatedAt());

        // Mapear datos del encargado (si existe)
        if (area.getEncargado() != null) {
            dto.setEncargadoId(area.getEncargado().getId());
            dto.setEncargadoNombre(area.getEncargado().getNombre() + " " + area.getEncargado().getApellido());
        }

        return dto;
    }
}