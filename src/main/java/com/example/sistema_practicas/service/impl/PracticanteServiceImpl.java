package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.PracticanteDTO;
import com.example.sistema_practicas.entity.*;
import com.example.sistema_practicas.repository.*;
import com.example.sistema_practicas.service.PracticanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PracticanteServiceImpl implements PracticanteService {

    private final PracticanteRepository practicanteRepository;
    private final UsuarioRepository usuarioRepository;
    private final AreaRepository areaRepository;
    private final UniversidadRepository universidadRepository;
    private final CarreraRepository carreraRepository;
    private final InstitutoRepository institutoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PracticanteDTO> listarTodos() {
        return practicanteRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> listarTodosUsuarioIds() {
        return practicanteRepository.findAll().stream()
                .map(p -> p.getUsuario() != null ? p.getUsuario().getId() : null)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PracticanteDTO> listarPorSupervisor(UUID supervisorId) {
        return practicanteRepository.findBySupervisorId(supervisorId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PracticanteDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PracticanteDTO obtenerPorUsuarioId(UUID usuarioId) {
        Practicante practicante = practicanteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró un perfil de practicante para este usuario"));
        return convertirADTO(practicante);
    }

    @Override
    public PracticanteDTO crear(PracticanteDTO dto) {
        if (practicanteRepository.existsByUsuarioId(dto.getUsuarioId())) {
            throw new IllegalArgumentException("Este usuario ya está registrado como practicante");
        }

        Practicante practicante = new Practicante();
        mapearDatos(practicante, dto);
        practicante.setCodigoAlumno(generarCodigoUnico());

        return convertirADTO(practicanteRepository.save(practicante));
    }

    @Override
    public PracticanteDTO actualizar(UUID id, PracticanteDTO dto) {
        Practicante practicante = buscarPorId(id);
        mapearDatos(practicante, dto);
        return convertirADTO(practicanteRepository.save(practicante));
    }

    private String generarCodigoUnico() {
        String codigo;
        do {
            String random = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            codigo = "ALU-" + random;
        } while (practicanteRepository.existsByCodigoAlumno(codigo));
        return codigo;
    }

    @Override
    public void eliminar(UUID id) {
        Practicante practicante = buscarPorId(id);
        // Baja lógica cambiando el estado (asumiendo que existe el estado "INACTIVO")
        practicante.setEstado("INACTIVO");
        practicanteRepository.save(practicante);
    }

    // --- Helpers ---

    private Practicante buscarPorId(UUID id) {
        return practicanteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado con ID: " + id));
    }

    private void mapearDatos(Practicante practicante, PracticanteDTO dto) {
        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        practicante.setUsuario(usuario);

        if (dto.getSupervisorId() != null) {
            Usuario supervisor = usuarioRepository.findById(dto.getSupervisorId())
                    .orElseThrow(() -> new IllegalArgumentException("Supervisor no encontrado"));
            practicante.setSupervisor(supervisor);
        } else {
            practicante.setSupervisor(null);
        }

        if (dto.getUniversidadId() != null && dto.getInstitutoId() != null) {
            throw new IllegalArgumentException(
                    "No puede asignar universidad e instituto al mismo tiempo. Selecciona uno."
            );
        }

        if (dto.getUniversidadId() != null) {
            Universidad uni = universidadRepository.findById(dto.getUniversidadId())
                    .orElseThrow(() -> new IllegalArgumentException("Universidad no encontrada"));
            practicante.setUniversidad(uni);
        } else {
            practicante.setUniversidad(null);
        }

        if (dto.getInstitutoId() != null) {
            Instituto inst = institutoRepository.findById(dto.getInstitutoId())
                    .orElseThrow(() -> new IllegalArgumentException("Instituto no encontrado"));
            practicante.setInstituto(inst);
        } else {
            practicante.setInstituto(null);
        }

        if (dto.getCarreraId() != null) {
            Carrera carrera = carreraRepository.findById(dto.getCarreraId())
                    .orElseThrow(() -> new IllegalArgumentException("Carrera no encontrada"));
            practicante.setCarrera(carrera);
        } else {
            practicante.setCarrera(null);
        }

        practicante.setCodigoUniversitario(dto.getCodigoUniversitario());
        practicante.setCiclo(dto.getCiclo());
        practicante.setFechaInicio(dto.getFechaInicio());
        practicante.setFechaFin(dto.getFechaFin());
        practicante.setEstado(dto.getEstado() != null ? dto.getEstado() : "ACTIVO");
        practicante.setPeriodicidadEvaluacion(dto.getPeriodicidadEvaluacion());
        practicante.setContactoEmergenciaNombre(dto.getContactoEmergenciaNombre());
        practicante.setContactoEmergenciaTelefono(dto.getContactoEmergenciaTelefono());
        practicante.setContactoEmergenciaParentesco(dto.getContactoEmergenciaParentesco());
        practicante.setTipoPractica(dto.getTipoPractica());
    }

    private PracticanteDTO convertirADTO(Practicante p) {
        PracticanteDTO dto = new PracticanteDTO();
        dto.setId(p.getId());

        if (p.getUsuario() != null) {
            dto.setUsuarioId(p.getUsuario().getId());
            dto.setNombreCompleto(p.getUsuario().getNombre() + " " + p.getUsuario().getApellido());
            if (p.getUsuario().getArea() != null) {
                dto.setAreaId(p.getUsuario().getArea().getId());
                dto.setAreaNombre(p.getUsuario().getArea().getNombre());
            }
        }

        if (p.getSupervisor() != null) {
            dto.setSupervisorId(p.getSupervisor().getId());
            dto.setSupervisorNombre(p.getSupervisor().getNombre() + " " + p.getSupervisor().getApellido());
        }

        if (p.getUniversidad() != null) {
            dto.setUniversidadId(p.getUniversidad().getId());
            dto.setUniversidadNombre(p.getUniversidad().getNombre());
        }

        if (p.getInstituto() != null) {
            dto.setInstitutoId(p.getInstituto().getId());
            dto.setInstitutoNombre(p.getInstituto().getNombre());
        }

        if (p.getCarrera() != null) {
            dto.setCarreraId(p.getCarrera().getId());
            dto.setCarreraNombre(p.getCarrera().getNombre());
        }

        dto.setCodigoUniversitario(p.getCodigoUniversitario());
        dto.setCiclo(p.getCiclo());
        dto.setFechaInicio(p.getFechaInicio());
        dto.setFechaFin(p.getFechaFin());
        dto.setEstado(p.getEstado());
        dto.setPeriodicidadEvaluacion(p.getPeriodicidadEvaluacion());
        dto.setContactoEmergenciaNombre(p.getContactoEmergenciaNombre());
        dto.setContactoEmergenciaTelefono(p.getContactoEmergenciaTelefono());
        dto.setContactoEmergenciaParentesco(p.getContactoEmergenciaParentesco());
        dto.setCodigoAlumno(p.getCodigoAlumno());
        dto.setTipoPractica(p.getTipoPractica());

        return dto;
    }
}