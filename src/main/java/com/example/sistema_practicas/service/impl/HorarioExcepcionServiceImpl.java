package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.HorarioExcepcionDTO;
import com.example.sistema_practicas.entity.HorarioExcepcion;
import com.example.sistema_practicas.entity.Practicante;
import com.example.sistema_practicas.entity.Usuario;
import com.example.sistema_practicas.repository.HorarioExcepcionRepository;
import com.example.sistema_practicas.repository.PracticanteRepository;
import com.example.sistema_practicas.repository.UsuarioRepository;
import com.example.sistema_practicas.service.HorarioExcepcionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class HorarioExcepcionServiceImpl implements HorarioExcepcionService {

    private static final Set<String> TIPOS_VALIDOS = Set.of(
            "LIBRE", "PERMISO", "VACACIONES", "CAMBIO_HORARIO", "HORARIO_ESPECIAL"
    );
    private static final Set<String> TIPOS_CON_HORAS = Set.of(
            "CAMBIO_HORARIO", "HORARIO_ESPECIAL"
    );

    private final HorarioExcepcionRepository excepcionRepository;
    private final PracticanteRepository practicanteRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<HorarioExcepcionDTO> listarTodos() {
        return excepcionRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioExcepcionDTO> listarPorPracticante(UUID practicanteId) {
        if (!practicanteRepository.existsById(practicanteId)) {
            throw new IllegalArgumentException("Practicante no encontrado con ID: " + practicanteId);
        }
        return excepcionRepository.findByPracticanteIdOrderByFechaDesc(practicanteId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioExcepcionDTO> listarActivasPorPracticante(UUID practicanteId) {
        return excepcionRepository
                .findByPracticanteIdAndActivoTrueOrderByFechaDesc(practicanteId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioExcepcionDTO> listarEnRango(UUID practicanteId, LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        return excepcionRepository.findActivasEnRango(practicanteId, desde, hasta).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioExcepcionDTO> listarMisExcepciones(UUID usuarioId) {
        Practicante p = practicanteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró perfil de practicante para este usuario"));
        return listarActivasPorPracticante(p.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioExcepcionDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public HorarioExcepcionDTO crear(HorarioExcepcionDTO dto, UUID registradoPorId) {
        Practicante practicante = practicanteRepository.findById(dto.getPracticanteId())
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        Usuario registrador = usuarioRepository.findById(registradoPorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario registrador no encontrado"));

        if (excepcionRepository.existsByPracticanteIdAndFecha(
                dto.getPracticanteId(), dto.getFecha())) {
            throw new IllegalArgumentException(
                    "Ya existe una excepción registrada para ese practicante en la fecha " + dto.getFecha());
        }

        validarTipoYHoras(dto);

        HorarioExcepcion ex = new HorarioExcepcion();
        ex.setPracticante(practicante);
        ex.setRegistradoPor(registrador);
        mapearDatos(ex, dto);

        return convertirADTO(excepcionRepository.save(ex));
    }

    @Override
    public HorarioExcepcionDTO actualizar(UUID id, HorarioExcepcionDTO dto) {
        HorarioExcepcion ex = buscarPorId(id);

        UUID practicanteId = ex.getPracticante().getId();
        if (dto.getFecha() != null && !dto.getFecha().equals(ex.getFecha())
                && excepcionRepository.existsByPracticanteIdAndFecha(practicanteId, dto.getFecha())) {
            throw new IllegalArgumentException(
                    "Ya existe otra excepción para ese practicante en la fecha " + dto.getFecha());
        }

        if (dto.getPracticanteId() == null) {
            dto.setPracticanteId(practicanteId);
        }
        if (dto.getFecha() == null) {
            dto.setFecha(ex.getFecha());
        }
        validarTipoYHoras(dto);

        mapearDatos(ex, dto);

        return convertirADTO(excepcionRepository.save(ex));
    }

    @Override
    public void eliminar(UUID id) {
        HorarioExcepcion ex = buscarPorId(id);
        // Baja lógica: conserva historial de cambios de agenda
        ex.setActivo(false);
        excepcionRepository.save(ex);
    }

    private void validarTipoYHoras(HorarioExcepcionDTO dto) {
        String tipo = dto.getTipo() == null ? "" : dto.getTipo().trim().toUpperCase();
        if (!TIPOS_VALIDOS.contains(tipo)) {
            throw new IllegalArgumentException(
                    "Tipo inválido. Valores permitidos: " + TIPOS_VALIDOS);
        }

        if (TIPOS_CON_HORAS.contains(tipo)) {
            if (dto.getHoraInicio() == null || dto.getHoraFin() == null) {
                throw new IllegalArgumentException(
                        "Los tipos " + TIPOS_CON_HORAS + " requieren hora de inicio y fin");
            }
            if (!dto.getHoraInicio().isBefore(dto.getHoraFin())) {
                throw new IllegalArgumentException(
                        "La hora de inicio debe ser anterior a la hora de fin");
            }
        } else {
            dto.setHoraInicio(null);
            dto.setHoraFin(null);
        }
    }

    private void mapearDatos(HorarioExcepcion ex, HorarioExcepcionDTO dto) {
        ex.setFecha(dto.getFecha());
        ex.setTipo(dto.getTipo().trim().toUpperCase());
        ex.setMotivo(dto.getMotivo() != null && !dto.getMotivo().isBlank()
                ? dto.getMotivo().trim() : null);
        ex.setHoraInicio(dto.getHoraInicio());
        ex.setHoraFin(dto.getHoraFin());
        if (dto.getActivo() != null) {
            ex.setActivo(dto.getActivo());
        }
    }

    private HorarioExcepcion buscarPorId(UUID id) {
        return excepcionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Excepción de horario no encontrada con ID: " + id));
    }

    private HorarioExcepcionDTO convertirADTO(HorarioExcepcion ex) {
        HorarioExcepcionDTO dto = new HorarioExcepcionDTO();
        dto.setId(ex.getId());
        dto.setFecha(ex.getFecha());
        dto.setHoraInicio(ex.getHoraInicio());
        dto.setHoraFin(ex.getHoraFin());
        dto.setTipo(ex.getTipo());
        dto.setMotivo(ex.getMotivo());
        dto.setActivo(ex.getActivo());
        dto.setCreatedAt(ex.getCreatedAt());
        dto.setUpdatedAt(ex.getUpdatedAt());

        if (ex.getPracticante() != null) {
            dto.setPracticanteId(ex.getPracticante().getId());
            if (ex.getPracticante().getUsuario() != null) {
                dto.setPracticanteNombre(
                        ex.getPracticante().getUsuario().getNombre() + " " +
                                ex.getPracticante().getUsuario().getApellido());
            }
        }

        if (ex.getRegistradoPor() != null) {
            dto.setRegistradoPorId(ex.getRegistradoPor().getId());
            dto.setRegistradoPorNombre(
                    ex.getRegistradoPor().getNombre() + " " +
                            ex.getRegistradoPor().getApellido());
        }

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioExcepcionDTO obtenerMiExcepcionHoy(UUID usuarioId) {
        Practicante p = practicanteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró perfil de practicante para este usuario"));
        return excepcionRepository.findActivaPorFecha(p.getId(), LocalDate.now())
                .map(this::convertirADTO)
                .orElse(null); // devuelve null si hoy no hay excepción
    }
}