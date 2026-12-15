package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.JustificacionDTO;
import com.example.sistema_practicas.entity.Asistencia;
import com.example.sistema_practicas.entity.Justificacion;
import com.example.sistema_practicas.entity.Usuario;
import com.example.sistema_practicas.repository.AsistenciaRepository;
import com.example.sistema_practicas.repository.JustificacionRepository;
import com.example.sistema_practicas.repository.UsuarioRepository;
import com.example.sistema_practicas.service.JustificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class JustificacionServiceImpl implements JustificacionService {

    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_APROBADA  = "APROBADA";
    public static final String ESTADO_RECHAZADA = "RECHAZADA";

    private static final Set<String> TIPOS_VALIDOS = Set.of(
            "ENFERMEDAD", "PERMISO_PERSONAL", "TRAMITE_DOCUMENTAL",
            "EMERGENCIA_FAMILIAR", "ACCIDENTE", "OTRO"
    );

    private final JustificacionRepository justificacionRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<JustificacionDTO> listarTodas() {
        return justificacionRepository.findByActivoTrueOrderByCreatedAtDesc().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JustificacionDTO> listarPendientes() {
        return justificacionRepository
                .findByEstadoAndActivoTrueOrderByCreatedAtAsc(ESTADO_PENDIENTE).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JustificacionDTO> listarPorAsistencia(UUID asistenciaId) {
        if (!asistenciaRepository.existsById(asistenciaId)) {
            throw new IllegalArgumentException("Asistencia no encontrada con ID: " + asistenciaId);
        }
        return justificacionRepository.findByAsistenciaIdAndActivoTrue(asistenciaId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JustificacionDTO> listarPorPracticante(UUID practicanteId) {
        return justificacionRepository
                .findByAsistenciaPracticanteIdAndActivoTrueOrderByCreatedAtDesc(practicanteId)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JustificacionDTO> listarMisJustificaciones(UUID usuarioId) {
        return justificacionRepository
                .findByAsistenciaPracticanteUsuarioIdAndActivoTrueOrderByCreatedAtDesc(usuarioId)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JustificacionDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public JustificacionDTO crear(JustificacionDTO dto, UUID usuarioId) {
        Asistencia asistencia = asistenciaRepository.findById(dto.getAsistenciaId())
                .orElseThrow(() -> new IllegalArgumentException("Asistencia no encontrada"));

        if (!esStaff()) {
            UUID duenoId = extraerUsuarioIdDePracticante(asistencia);
            if (duenoId == null || !duenoId.equals(usuarioId)) {
                throw new AccessDeniedException(
                        "No puede crear justificaciones para asistencias de otros practicantes");
            }
        }

        // Solo una justificación vigente por asistencia
        if (justificacionRepository.existsByAsistenciaIdAndEstadoInAndActivoTrue(
                asistencia.getId(), List.of(ESTADO_PENDIENTE, ESTADO_APROBADA))) {
            throw new IllegalArgumentException(
                    "Ya existe una justificación vigente (pendiente o aprobada) para esta asistencia");
        }

        validarTipo(dto.getTipo());

        Justificacion j = new Justificacion();
        j.setAsistencia(asistencia);
        j.setTipo(dto.getTipo().trim().toUpperCase());
        j.setDescripcion(dto.getDescripcion().trim());
        j.setArchivoUrl(limpiarTexto(dto.getArchivoUrl()));
        j.setEstado(ESTADO_PENDIENTE);

        return convertirADTO(justificacionRepository.save(j));
    }

    @Override
    public JustificacionDTO aprobar(UUID id, UUID aprobadorId) {
        Justificacion j = buscarPorId(id);

        if (!ESTADO_PENDIENTE.equals(j.getEstado())) {
            throw new IllegalArgumentException(
                    "Solo se pueden aprobar justificaciones en estado PENDIENTE");
        }

        Usuario aprobador = usuarioRepository.findById(aprobadorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario aprobador no encontrado"));

        j.setEstado(ESTADO_APROBADA);
        j.setAprobadoPor(aprobador);
        j.setFechaAprobacion(LocalDateTime.now());
        j.setMotivoRechazo(null);

        Asistencia asistencia = j.getAsistencia();
        if (asistencia != null
                && !"JUSTIFICADO".equalsIgnoreCase(asistencia.getEstado())) {
            asistencia.setEstado("JUSTIFICADO");
            asistenciaRepository.save(asistencia);
        }

        return convertirADTO(justificacionRepository.save(j));
    }

    @Override
    public JustificacionDTO rechazar(UUID id, String motivo, UUID aprobadorId) {
        Justificacion j = buscarPorId(id);

        if (!ESTADO_PENDIENTE.equals(j.getEstado())) {
            throw new IllegalArgumentException(
                    "Solo se pueden rechazar justificaciones en estado PENDIENTE");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo del rechazo es obligatorio");
        }

        Usuario aprobador = usuarioRepository.findById(aprobadorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario aprobador no encontrado"));

        j.setEstado(ESTADO_RECHAZADA);
        j.setAprobadoPor(aprobador);
        j.setFechaAprobacion(LocalDateTime.now());
        j.setMotivoRechazo(motivo.trim());

        return convertirADTO(justificacionRepository.save(j));
    }

    @Override
    public void eliminar(UUID id, UUID usuarioId) {
        Justificacion j = buscarPorId(id);

        boolean staff = esStaff();
        boolean dueno = esDuenoDeAsistencia(j.getAsistencia(), usuarioId);

        if (!staff && !dueno) {
            throw new AccessDeniedException(
                    "No tiene permiso para eliminar esta justificación");
        }

        // Un practicante solo puede cancelar mientras esté PENDIENTE
        if (!staff && !ESTADO_PENDIENTE.equals(j.getEstado())) {
            throw new IllegalArgumentException(
                    "Solo puede cancelar justificaciones en estado PENDIENTE");
        }

        j.setActivo(false);
        justificacionRepository.save(j);
    }

    private void validarTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("El tipo de justificación es obligatorio");
        }
        String normalizado = tipo.trim().toUpperCase();
        if (!TIPOS_VALIDOS.contains(normalizado)) {
            throw new IllegalArgumentException(
                    "Tipo inválido. Valores permitidos: " + TIPOS_VALIDOS);
        }
    }

    private String limpiarTexto(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private Justificacion buscarPorId(UUID id) {
        return justificacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Justificación no encontrada con ID: " + id));
    }

    private UUID extraerUsuarioIdDePracticante(Asistencia asistencia) {
        if (asistencia == null || asistencia.getPracticante() == null
                || asistencia.getPracticante().getUsuario() == null) {
            return null;
        }
        return asistencia.getPracticante().getUsuario().getId();
    }

    private boolean esDuenoDeAsistencia(Asistencia asistencia, UUID usuarioId) {
        UUID dueno = extraerUsuarioIdDePracticante(asistencia);
        return dueno != null && dueno.equals(usuarioId);
    }

    private boolean esStaff() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) return false;
        return auth.getAuthorities().stream()
                .anyMatch(a -> Arrays.asList("ROLE_ADMIN", "ROLE_RRHH")
                        .contains(a.getAuthority()));
    }

    private JustificacionDTO convertirADTO(Justificacion j) {
        JustificacionDTO dto = new JustificacionDTO();
        dto.setId(j.getId());
        dto.setTipo(j.getTipo());
        dto.setDescripcion(j.getDescripcion());
        dto.setArchivoUrl(j.getArchivoUrl());
        dto.setEstado(j.getEstado());
        dto.setFechaAprobacion(j.getFechaAprobacion());
        dto.setMotivoRechazo(j.getMotivoRechazo());
        dto.setActivo(j.getActivo());
        dto.setCreatedAt(j.getCreatedAt());
        dto.setUpdatedAt(j.getUpdatedAt());

        Asistencia a = j.getAsistencia();
        if (a != null) {
            dto.setAsistenciaId(a.getId());
            dto.setAsistenciaFecha(a.getFecha());
            if (a.getPracticante() != null && a.getPracticante().getUsuario() != null) {
                dto.setPracticanteNombre(
                        a.getPracticante().getUsuario().getNombre() + " " +
                                a.getPracticante().getUsuario().getApellido());
            }
        }

        if (j.getAprobadoPor() != null) {
            dto.setAprobadoPorId(j.getAprobadoPor().getId());
            dto.setAprobadoPorNombre(
                    j.getAprobadoPor().getNombre() + " " +
                            j.getAprobadoPor().getApellido());
        }

        return dto;
    }
}