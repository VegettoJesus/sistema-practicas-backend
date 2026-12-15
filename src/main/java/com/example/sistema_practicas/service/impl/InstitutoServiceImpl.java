package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.InstitutoDTO;
import com.example.sistema_practicas.entity.Instituto;
import com.example.sistema_practicas.repository.InstitutoRepository;
import com.example.sistema_practicas.service.InstitutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class InstitutoServiceImpl implements InstitutoService {

    private final InstitutoRepository institutoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<InstitutoDTO> listarTodos() {
        return institutoRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstitutoDTO> listarActivos() {
        return institutoRepository.findAll().stream()
                .filter(Instituto::getActivo)
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InstitutoDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public InstitutoDTO crear(InstitutoDTO dto) {
        String nombre = dto.getNombre().trim();

        if (institutoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un instituto con el nombre: " + nombre);
        }

        Instituto instituto = new Instituto();
        instituto.setNombre(nombre);
        instituto.setSiglas(limpiarTexto(dto.getSiglas()));
        instituto.setGestion(limpiarTexto(dto.getGestion()));
        instituto.setActivo(dto.getActivo() != null ? dto.getActivo() : true);

        return convertirADTO(institutoRepository.save(instituto));
    }

    @Override
    public InstitutoDTO actualizar(UUID id, InstitutoDTO dto) {
        Instituto instituto = buscarPorId(id);
        String nuevoNombre = dto.getNombre().trim();

        if (!instituto.getNombre().equalsIgnoreCase(nuevoNombre)
                && institutoRepository.existsByNombreIgnoreCase(nuevoNombre)) {
            throw new IllegalArgumentException("Ya existe otro instituto con el nombre: " + nuevoNombre);
        }

        instituto.setNombre(nuevoNombre);
        instituto.setSiglas(limpiarTexto(dto.getSiglas()));
        instituto.setGestion(limpiarTexto(dto.getGestion()));

        if (dto.getActivo() != null) {
            instituto.setActivo(dto.getActivo());
        }

        return convertirADTO(institutoRepository.save(instituto));
    }

    @Override
    public void eliminar(UUID id) {
        Instituto instituto = buscarPorId(id);
        instituto.setActivo(false);
        institutoRepository.save(instituto);
    }

    private Instituto buscarPorId(UUID id) {
        return institutoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Instituto no encontrado con ID: " + id));
    }

    private String limpiarTexto(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private InstitutoDTO convertirADTO(Instituto instituto) {
        InstitutoDTO dto = new InstitutoDTO();
        dto.setId(instituto.getId());
        dto.setNombre(instituto.getNombre());
        dto.setSiglas(instituto.getSiglas());
        dto.setGestion(instituto.getGestion());
        dto.setActivo(instituto.getActivo());
        dto.setCreatedAt(instituto.getCreatedAt());
        return dto;
    }
}