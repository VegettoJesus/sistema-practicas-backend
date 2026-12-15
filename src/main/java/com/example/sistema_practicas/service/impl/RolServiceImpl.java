package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.RolDTO;
import com.example.sistema_practicas.entity.Rol;
import com.example.sistema_practicas.repository.RolRepository;
import com.example.sistema_practicas.service.RolService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RolServiceImpl implements RolService {

    private static final Set<String> ROLES_PROTEGIDOS =
            Set.of("ADMIN", "RRHH", "PRACTICANTE");

    private final RolRepository rolRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RolDTO> listarTodos() {
        return rolRepository.findAll().stream()
                .sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()))
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RolDTO> listarRolesStaff() {
        return rolRepository.findRolesStaff().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RolDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public RolDTO crear(RolDTO dto) {
        String nombre = normalizarNombre(dto.getNombre());

        if (rolRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un rol con el nombre: " + nombre);
        }

        Rol rol = new Rol();
        rol.setNombre(nombre);
        rol.setDescripcion(limpiarTexto(dto.getDescripcion()));

        return convertirADTO(rolRepository.save(rol));
    }

    @Override
    public RolDTO actualizar(UUID id, RolDTO dto) {
        Rol rol = buscarPorId(id);
        String nombreAnterior = rol.getNombre();
        String nombreNuevo = normalizarNombre(dto.getNombre());

        if (!nombreAnterior.equalsIgnoreCase(nombreNuevo)
                && rolRepository.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new IllegalArgumentException("Ya existe otro rol con el nombre: " + nombreNuevo);
        }

        if (ROLES_PROTEGIDOS.contains(nombreAnterior)
                && !nombreAnterior.equals(nombreNuevo)) {
            throw new IllegalArgumentException(
                    "El rol " + nombreAnterior + " es del sistema y no se puede renombrar");
        }

        rol.setNombre(nombreNuevo);
        rol.setDescripcion(limpiarTexto(dto.getDescripcion()));

        return convertirADTO(rolRepository.save(rol));
    }

    @Override
    public void eliminar(UUID id) {
        Rol rol = buscarPorId(id);

        if (ROLES_PROTEGIDOS.contains(rol.getNombre())) {
            throw new IllegalArgumentException(
                    "El rol " + rol.getNombre() + " es del sistema y no se puede eliminar");
        }

        long usuariosConRol = rolRepository.countUsuariosConRol(rol.getId());
        if (usuariosConRol > 0) {
            throw new IllegalArgumentException(
                    "No se puede eliminar el rol " + rol.getNombre()
                            + " porque tiene " + usuariosConRol + " usuario(s) asignado(s)");
        }

        rolRepository.delete(rol);
    }

    // ---------- Helpers ----------

    private Rol buscarPorId(UUID id) {
        return rolRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado con ID: " + id));
    }

    private String normalizarNombre(String nombre) {
        return nombre == null ? null : nombre.trim().toUpperCase();
    }

    private String limpiarTexto(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private RolDTO convertirADTO(Rol rol) {
        RolDTO dto = new RolDTO();
        dto.setId(rol.getId());
        dto.setNombre(rol.getNombre());
        dto.setDescripcion(rol.getDescripcion());
        dto.setCreatedAt(rol.getCreatedAt());
        dto.setProtegido(ROLES_PROTEGIDOS.contains(rol.getNombre()));
        return dto;
    }
}