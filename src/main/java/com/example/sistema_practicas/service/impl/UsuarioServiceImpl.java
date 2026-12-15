package com.example.sistema_practicas.service.impl;
import com.example.sistema_practicas.dto.UsuarioDTO;
import com.example.sistema_practicas.entity.Area;
import com.example.sistema_practicas.entity.Rol;
import com.example.sistema_practicas.entity.Usuario;
import com.example.sistema_practicas.repository.AreaRepository;
import com.example.sistema_practicas.repository.RolRepository;
import com.example.sistema_practicas.repository.UsuarioRepository;
import com.example.sistema_practicas.service.UsuarioService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final AreaRepository areaRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<UsuarioDTO> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public UsuarioDTO obtenerPorId(UUID id) {
        Usuario usuario = buscarPorId(id);
        return convertirADTO(usuario);
    }

    @Override
    public UsuarioDTO crear(UsuarioDTO dto) {
        String email = dto.getEmail().trim().toLowerCase();

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Ya existe un usuario con ese email");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(dto.getNombre().trim());
        usuario.setApellido(dto.getApellido().trim());
        usuario.setEmail(email);
        usuario.setNumeroDocumento(dto.getNumeroDocumento());
        usuario.setTelefono(dto.getTelefono());
        usuario.setGenero(limpiarGenero(dto.getGenero()));
        if (dto.getAreaId() != null) {
            Area area = areaRepository.findById(dto.getAreaId())
                    .orElseThrow(() -> new IllegalArgumentException("Área no encontrada"));
            usuario.setArea(area);
        }
        usuario.setActivo(dto.getActivo() != null ? dto.getActivo() : true);
        usuario.setPassword(passwordEncoder.encode(resolvePassword(dto)));
        usuario.setRoles(resolverRoles(dto.getRoles()));
        return convertirADTO(usuarioRepository.save(usuario));
    }

    @Override
    public UsuarioDTO actualizar(UUID id, UsuarioDTO dto) {
        Usuario usuario = buscarPorId(id);

        String nuevoEmail = dto.getEmail().trim().toLowerCase();

        if (!usuario.getEmail().equalsIgnoreCase(nuevoEmail)
                && usuarioRepository.existsByEmailIgnoreCase(nuevoEmail)) {
            throw new IllegalArgumentException("Ya existe otro usuario con ese email");
        }

        if (dto.getAreaId() != null) {
            Area area = areaRepository.findById(dto.getAreaId())
                    .orElseThrow(() -> new IllegalArgumentException("Área no encontrada"));
            usuario.setArea(area);
        } else {
            usuario.setArea(null);
        }

        usuario.setNombre(dto.getNombre().trim());
        usuario.setApellido(dto.getApellido().trim());
        usuario.setEmail(nuevoEmail);
        usuario.setNumeroDocumento(dto.getNumeroDocumento());
        usuario.setTelefono(dto.getTelefono());
        usuario.setGenero(limpiarGenero(dto.getGenero()));

        if (dto.getActivo() != null) {
            usuario.setActivo(dto.getActivo());
        }

        if (dto.getRoles() != null) {
            usuario.setRoles(resolverRoles(dto.getRoles()));
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        return convertirADTO(usuarioRepository.save(usuario));
    }

    @Override
    public void eliminar(UUID id) {
        Usuario usuario = buscarPorId(id);

        // Baja lógica recomendada
        usuario.setActivo(false);
        usuarioRepository.save(usuario);

        // Si realmente quieres borrado físico:
        // usuarioRepository.delete(usuario);
        // Pero puede fallar por FKs de practicante, asistencias, evaluaciones, etc.
    }

    private Usuario buscarPorId(UUID id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));
    }

    private Set<Rol> resolverRoles(List<String> nombres) {
        if (nombres == null || nombres.isEmpty()) {
            return new HashSet<>();
            // o asignar rol por defecto:
            // return Set.of(rolRepository.findByNombreIgnoreCase("PRACTICANTE")
            //        .orElseThrow(() -> new IllegalArgumentException("Rol PRACTICANTE no existe")));
        }

        List<Rol> roles = rolRepository.findByNombreIn(nombres);

        if (roles.size() != new HashSet<>(nombres).size()) {
            throw new IllegalArgumentException("Uno o más roles no existen");
        }

        return new HashSet<>(roles);
    }

    private String resolvePassword(UsuarioDTO dto) {

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            return dto.getPassword().trim();
        }

        if (dto.getNumeroDocumento() != null && !dto.getNumeroDocumento().isBlank()) {
            return dto.getNumeroDocumento().trim();
        }

        throw new IllegalArgumentException(
                "Debes indicar una contraseña o un número de documento (se usará como contraseña por defecto)."
        );
    }

    private UsuarioDTO convertirADTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setApellido(usuario.getApellido());
        dto.setEmail(usuario.getEmail());
        dto.setNumeroDocumento(usuario.getNumeroDocumento());
        dto.setTelefono(usuario.getTelefono());
        dto.setGenero(usuario.getGenero());
        dto.setActivo(usuario.getActivo());

        if (usuario.getRoles() != null) {
            dto.setRoles(usuario.getRoles()
                    .stream()
                    .map(Rol::getNombre)
                    .toList());
        }

        if (usuario.getArea() != null) {
            dto.setAreaId(usuario.getArea().getId());
            dto.setAreaNombre(usuario.getArea().getNombre());
        }

        return dto;
    }

    private String limpiarGenero(String genero) {
        if (genero == null) return null;
        String g = genero.trim().toUpperCase();
        return g.isEmpty() ? null : g;
    }
}
