package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.EvaluacionDTO;
import com.example.sistema_practicas.entity.*;
import com.example.sistema_practicas.repository.*;
import com.example.sistema_practicas.service.EvaluacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class EvaluacionServiceImpl implements EvaluacionService {

    public static final String ESTADO_BORRADOR   = "BORRADOR";
    public static final String ESTADO_COMPLETADA = "COMPLETADA";
    public static final String ESTADO_ANULADA    = "ANULADA";

    private final EvaluacionRepository evaluacionRepository;
    private final PracticanteRepository practicanteRepository;
    private final PeriodoRepository periodoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CriterioEvaluacionRepository criterioRepository;
    private final NotaRepository notaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EvaluacionDTO> listarTodas() {
        return evaluacionRepository.findByActivoTrueOrderByCreatedAtDesc().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluacionDTO> listarPorSupervisor(UUID supervisorId) {
        return evaluacionRepository
                .findByPracticanteSupervisorIdAndActivoTrueOrderByCreatedAtDesc(supervisorId)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluacionDTO> listarPorPracticante(UUID practicanteId) {
        return evaluacionRepository
                .findByPracticanteIdAndActivoTrueOrderByCreatedAtDesc(practicanteId)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluacionDTO> listarPorPeriodo(UUID periodoId) {
        return evaluacionRepository
                .findByPeriodoIdAndActivoTrueOrderByCreatedAtDesc(periodoId)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluacionDTO> listarPorEvaluador(UUID evaluadorId) {
        return evaluacionRepository
                .findByEvaluadorIdAndActivoTrueOrderByCreatedAtDesc(evaluadorId)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluacionDTO> listarMisEvaluaciones(UUID usuarioId) {
        Practicante p = practicanteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró perfil de practicante para este usuario"));
        return listarPorPracticante(p.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public EvaluacionDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public EvaluacionDTO crear(EvaluacionDTO dto, UUID creadorId) {
        Practicante practicante = practicanteRepository.findById(dto.getPracticanteId())
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        Periodo periodo = periodoRepository.findById(dto.getPeriodoId())
                .orElseThrow(() -> new IllegalArgumentException("Periodo no encontrado"));

        if (Boolean.FALSE.equals(periodo.getActivo())) {
            throw new IllegalArgumentException("No se puede evaluar un periodo inactivo");
        }

        Usuario evaluador;
        if (dto.getEvaluadorId() != null
                && !dto.getEvaluadorId().equals(creadorId)
                && !esAdmin()) {
            throw new AccessDeniedException(
                    "Solo ADMIN puede designar un evaluador distinto a sí mismo");
        }
        UUID evaluadorId = dto.getEvaluadorId() != null ? dto.getEvaluadorId() : creadorId;
        evaluador = usuarioRepository.findById(evaluadorId)
                .orElseThrow(() -> new IllegalArgumentException("Evaluador no encontrado"));

        if (esPracticante(evaluador)) {
            throw new IllegalArgumentException("Un practicante no puede ser evaluador");
        }

        if (evaluacionRepository.existsByPracticanteIdAndEvaluadorIdAndPeriodoIdAndActivoTrue(
                practicante.getId(), evaluador.getId(), periodo.getId())) {
            throw new IllegalArgumentException(
                    "Ya existe una evaluación activa de este evaluador para este practicante en este periodo");
        }

        Evaluacion e = new Evaluacion();
        e.setPracticante(practicante);
        e.setEvaluador(evaluador);
        e.setPeriodo(periodo);
        e.setComentario(limpiarTexto(dto.getComentario()));
        e.setEstado(ESTADO_BORRADOR);
        // fechaEvaluacion se setea al finalizar, no al crear.

        return convertirADTO(evaluacionRepository.save(e));
    }

    @Override
    public EvaluacionDTO actualizar(UUID id, EvaluacionDTO dto) {
        Evaluacion e = buscarPorId(id);

        validarPeriodoActivo(e);

        if (ESTADO_COMPLETADA.equals(e.getEstado())) {
            throw new IllegalArgumentException(
                    "No se puede modificar una evaluación COMPLETADA. Anúlala primero si necesitas rehacerla.");
        }
        if (ESTADO_ANULADA.equals(e.getEstado())) {
            throw new IllegalArgumentException(
                    "No se puede modificar una evaluación ANULADA");
        }

        // El periodo no se puede cambiar: reescribe histórico. Cambia la evaluación y crea otra.
        if (dto.getPeriodoId() != null && !dto.getPeriodoId().equals(e.getPeriodo().getId())) {
            throw new IllegalArgumentException(
                    "No se puede cambiar el periodo de una evaluación existente. " +
                            "Anula esta y crea una nueva.");
        }

        // El practicante tampoco se puede cambiar.
        if (dto.getPracticanteId() != null
                && !dto.getPracticanteId().equals(e.getPracticante().getId())) {
            throw new IllegalArgumentException(
                    "No se puede cambiar el practicante de una evaluación existente");
        }

        // El evaluador: solo ADMIN puede reasignarlo.
        if (dto.getEvaluadorId() != null
                && !dto.getEvaluadorId().equals(e.getEvaluador().getId())) {
            if (!esAdmin()) {
                throw new AccessDeniedException(
                        "Solo ADMIN puede cambiar el evaluador");
            }
            Usuario nuevo = usuarioRepository.findById(dto.getEvaluadorId())
                    .orElseThrow(() -> new IllegalArgumentException("Evaluador no encontrado"));
            if (esPracticante(nuevo)) {
                throw new IllegalArgumentException("Un practicante no puede ser evaluador");
            }
            e.setEvaluador(nuevo);
        }

        if (dto.getComentario() != null) {
            e.setComentario(limpiarTexto(dto.getComentario()));
        }

        return convertirADTO(evaluacionRepository.save(e));
    }

    @Override
    public EvaluacionDTO finalizar(UUID id) {
        Evaluacion e = buscarPorId(id);

        validarPeriodoActivo(e);

        if (!ESTADO_BORRADOR.equals(e.getEstado())) {
            throw new IllegalArgumentException(
                    "Solo se pueden finalizar evaluaciones en estado BORRADOR");
        }

        UUID areaId = e.getPracticante() != null
                && e.getPracticante().getUsuario() != null
                && e.getPracticante().getUsuario().getArea() != null
                ? e.getPracticante().getUsuario().getArea().getId() : null;

        if (areaId != null) {
            long totalCriterios = criterioRepository.findByAreaIdOrGlobal(areaId).stream()
                    .filter(c -> Boolean.TRUE.equals(c.getActivo()))
                    .filter(c -> c.getPeso() != null)
                    .count();
            long totalNotas = notaRepository.findByEvaluacionId(e.getId()).size();

            if (totalCriterios > 0 && totalNotas < totalCriterios) {
                throw new IllegalArgumentException(
                        "Faltan notas por calificar: " + totalNotas + "/" + totalCriterios);
            }
        } else {
            long totalCriterios = criterioRepository.findGlobales().stream()
                    .filter(c -> Boolean.TRUE.equals(c.getActivo()))
                    .filter(c -> c.getPeso() != null)
                    .count();
            long totalNotas = notaRepository.findByEvaluacionId(e.getId()).size();

            if (totalCriterios > 0 && totalNotas < totalCriterios) {
                throw new IllegalArgumentException(
                        "Faltan notas por calificar: " + totalNotas + "/" + totalCriterios);
            }
        }

        e.setEstado(ESTADO_COMPLETADA);
        e.setFechaEvaluacion(LocalDateTime.now());

        return convertirADTO(evaluacionRepository.save(e));
    }

    @Override
    public EvaluacionDTO anular(UUID id) {
        Evaluacion e = buscarPorId(id);

        if (ESTADO_ANULADA.equals(e.getEstado())) {
            throw new IllegalArgumentException("La evaluación ya está ANULADA");
        }

        e.setEstado(ESTADO_ANULADA);
        return convertirADTO(evaluacionRepository.save(e));
    }

    @Override
    public void eliminar(UUID id) {
        Evaluacion e = buscarPorId(id);
        validarPeriodoActivo(e);
        e.setActivo(false);
        evaluacionRepository.save(e);
    }

    private Evaluacion buscarPorId(UUID id) {
        return evaluacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Evaluación no encontrada con ID: " + id));
    }

    private String limpiarTexto(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private boolean esAdmin() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) return false;
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private boolean esPracticante(Usuario u) {
        if (u.getRoles() == null) return false;
        return u.getRoles().stream()
                .anyMatch(r -> "PRACTICANTE".equalsIgnoreCase(r.getNombre()));
    }

    private void validarPeriodoActivo(Evaluacion e) {
        if (e.getPeriodo() != null && Boolean.FALSE.equals(e.getPeriodo().getActivo())) {
            throw new IllegalArgumentException(
                    "No se puede modificar la evaluación: el período '" +
                            e.getPeriodo().getNombre() + "' está inactivo (cerrado)."
            );
        }
    }

    private EvaluacionDTO convertirADTO(Evaluacion e) {
        EvaluacionDTO dto = new EvaluacionDTO();
        dto.setId(e.getId());
        dto.setComentario(e.getComentario());
        dto.setFechaEvaluacion(e.getFechaEvaluacion());
        dto.setEstado(e.getEstado());
        dto.setActivo(e.getActivo());
        dto.setCreatedAt(e.getCreatedAt());
        dto.setUpdatedAt(e.getUpdatedAt());

        if (e.getPracticante() != null) {
            dto.setPracticanteId(e.getPracticante().getId());
            if (e.getPracticante().getUsuario() != null) {
                dto.setPracticanteNombre(
                        e.getPracticante().getUsuario().getNombre() + " " +
                                e.getPracticante().getUsuario().getApellido());
            }
        }

        if (e.getEvaluador() != null) {
            dto.setEvaluadorId(e.getEvaluador().getId());
            dto.setEvaluadorNombre(
                    e.getEvaluador().getNombre() + " " +
                            e.getEvaluador().getApellido());
        }

        if (e.getPeriodo() != null) {
            dto.setPeriodoId(e.getPeriodo().getId());
            dto.setPeriodoNombre(e.getPeriodo().getNombre());
            dto.setPeriodoActivo(e.getPeriodo().getActivo());
        }

        List<Nota> notas = notaRepository.findByEvaluacionId(e.getId());
        dto.setCantidadNotas(notas.size());

        BigDecimal sumaPonderada = BigDecimal.ZERO;
        BigDecimal pesoTotal = BigDecimal.ZERO;

        for (Nota n : notas) {
            BigDecimal peso = n.getPesoAplicado() != null
                    ? n.getPesoAplicado()
                    : n.getCriterio().getPeso();

            if (peso == null) continue;

            sumaPonderada = sumaPonderada.add(
                    n.getPuntaje().multiply(peso).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
            );

            pesoTotal = pesoTotal.add(peso);
        }

        if (pesoTotal.compareTo(BigDecimal.ZERO) > 0) {
            dto.setPromedio(
                    sumaPonderada
                            .multiply(BigDecimal.valueOf(100))
                            .divide(pesoTotal, 2, RoundingMode.HALF_UP)
            );
        } else {
            dto.setPromedio(BigDecimal.ZERO);
        }

        return dto;
    }
}