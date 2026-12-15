package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.UniversidadDTO;
import com.example.sistema_practicas.entity.Universidad;
import com.example.sistema_practicas.repository.UniversidadRepository;
import com.example.sistema_practicas.service.UniversidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UniversidadServiceImpl implements UniversidadService {

    private final UniversidadRepository universidadRepository;

    @Override
    @Transactional(readOnly = true)
    public List<UniversidadDTO> listarTodas() {
        return universidadRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UniversidadDTO> listarActivas() {
        return universidadRepository.findAll().stream()
                .filter(Universidad::getActivo) // Solo las que tienen activo = true
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UniversidadDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public UniversidadDTO crear(UniversidadDTO dto) {
        String nombre = dto.getNombre().trim();

        if (universidadRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe una universidad con el nombre: " + nombre);
        }

        Universidad universidad = new Universidad();
        universidad.setNombre(nombre);
        universidad.setSiglas(limpiarTexto(dto.getSiglas()));
        universidad.setGestion(limpiarTexto(dto.getGestion()));
        universidad.setActivo(dto.getActivo() != null ? dto.getActivo() : true);

        return convertirADTO(universidadRepository.save(universidad));
    }

    @Override
    public UniversidadDTO actualizar(UUID id, UniversidadDTO dto) {
        Universidad universidad = buscarPorId(id);
        String nuevoNombre = dto.getNombre().trim();

        // Si cambió el nombre, validar que no exista otra universidad con ese nombre
        if (!universidad.getNombre().equalsIgnoreCase(nuevoNombre)
                && universidadRepository.existsByNombreIgnoreCase(nuevoNombre)) {
            throw new IllegalArgumentException("Ya existe otra universidad con el nombre: " + nuevoNombre);
        }

        universidad.setNombre(nuevoNombre);
        universidad.setSiglas(limpiarTexto(dto.getSiglas()));
        universidad.setGestion(limpiarTexto(dto.getGestion()));

        if (dto.getActivo() != null) {
            universidad.setActivo(dto.getActivo());
        }

        return convertirADTO(universidadRepository.save(universidad));
    }

    @Override
    public void eliminar(UUID id) {
        Universidad universidad = buscarPorId(id);

        // Baja lógica: No la borramos de la BD para no romper relaciones con practicantes
        universidad.setActivo(false);
        universidadRepository.save(universidad);
    }

    // --- Helpers ---

    private Universidad buscarPorId(UUID id) {
        return universidadRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Universidad no encontrada con ID: " + id));
    }

    private String limpiarTexto(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private UniversidadDTO convertirADTO(Universidad universidad) {
        UniversidadDTO dto = new UniversidadDTO();
        dto.setId(universidad.getId());
        dto.setNombre(universidad.getNombre());
        dto.setSiglas(universidad.getSiglas());
        dto.setGestion(universidad.getGestion());
        dto.setActivo(universidad.getActivo());
        dto.setCreatedAt(universidad.getCreatedAt());
        return dto;
    }
}