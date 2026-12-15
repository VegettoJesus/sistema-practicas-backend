package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.AsistenciaDTO;
import com.example.sistema_practicas.entity.Asistencia;
import com.example.sistema_practicas.entity.AsistenciaHistorial;
import com.example.sistema_practicas.entity.Practicante;
import com.example.sistema_practicas.entity.Usuario;
import com.example.sistema_practicas.repository.*;
import com.example.sistema_practicas.service.AsistenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AsistenciaServiceImpl implements AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final PracticanteRepository practicanteRepository;
    private final UsuarioRepository usuarioRepository;
    private final AsistenciaHistorialRepository historialRepository;
    private final JustificacionRepository justificacionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaDTO> listarTodas() {
        return asistenciaRepository.findByActivoTrueOrderByFechaDesc().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaDTO> listarPorSupervisor(UUID supervisorId) {
        return asistenciaRepository
                .findByPracticanteSupervisorIdAndActivoTrueOrderByFechaDesc(supervisorId)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaDTO> listarPorPracticante(UUID practicanteId) {
        return asistenciaRepository
                .findByPracticanteIdAndActivoTrueOrderByFechaDesc(practicanteId)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaDTO> listarMisAsistencias(UUID usuarioId) {
        Practicante practicante = practicanteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró perfil de practicante para este usuario"));
        return listarPorPracticante(practicante.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public AsistenciaDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public AsistenciaDTO registrar(AsistenciaDTO dto, UUID registradoPorId) {
        if ("JUSTIFICADO".equalsIgnoreCase(dto.getEstado())) {
            throw new IllegalArgumentException(
                    "No puede crear una asistencia directamente como JUSTIFICADO. " +
                            "Regístrela primero y luego apruebe la justificación correspondiente.");
        }

        if (asistenciaRepository.existsByPracticanteIdAndFechaAndActivoTrue(
                dto.getPracticanteId(), dto.getFecha())) {
            throw new IllegalArgumentException(
                    "Ya existe una asistencia activa para ese practicante en la fecha " + dto.getFecha());
        }

        Practicante practicante = practicanteRepository.findById(dto.getPracticanteId())
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        Usuario registrador = usuarioRepository.findById(registradoPorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario registrador no encontrado"));

        Asistencia asistencia = new Asistencia();
        asistencia.setPracticante(practicante);
        asistencia.setFecha(dto.getFecha());
        asistencia.setHoraEntrada(dto.getHoraEntrada());
        asistencia.setHoraSalida(dto.getHoraSalida());
        asistencia.setEstado(dto.getEstado());
        asistencia.setObservacion(dto.getObservacion());
        asistencia.setRegistradoPor(registrador);

        calcularMinutosTrabajados(asistencia);

        return convertirADTO(asistenciaRepository.save(asistencia));
    }

    @Override
    public AsistenciaDTO actualizar(UUID id, AsistenciaDTO dto, UUID usuarioId) {
        Asistencia asistencia = buscarPorId(id);
        Usuario modificador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario modificador no encontrado"));

        boolean pasaAJustificado =
                "JUSTIFICADO".equalsIgnoreCase(dto.getEstado())
                        && !"JUSTIFICADO".equalsIgnoreCase(asistencia.getEstado());

        if (pasaAJustificado) {
            boolean tieneAprobada = justificacionRepository
                    .existsByAsistenciaIdAndEstadoInAndActivoTrue(
                            asistencia.getId(),
                            List.of(JustificacionServiceImpl.ESTADO_APROBADA));

            if (!tieneAprobada) {
                throw new IllegalArgumentException(
                        "No puede marcar la asistencia como JUSTIFICADO sin una justificación aprobada");
            }
        }

        // Comparar y registrar historial de cambios
        registrarCambio(asistencia, "Hora Entrada", asistencia.getHoraEntrada(), dto.getHoraEntrada(), modificador);
        registrarCambio(asistencia, "Hora Salida", asistencia.getHoraSalida(), dto.getHoraSalida(), modificador);
        registrarCambio(asistencia, "Estado", asistencia.getEstado(), dto.getEstado(), modificador);
        registrarCambio(asistencia, "Observación", asistencia.getObservacion(), dto.getObservacion(), modificador);

        // Aplicar cambios
        asistencia.setHoraEntrada(dto.getHoraEntrada());
        asistencia.setHoraSalida(dto.getHoraSalida());
        asistencia.setEstado(dto.getEstado());
        asistencia.setObservacion(dto.getObservacion());

        calcularMinutosTrabajados(asistencia);

        return convertirADTO(asistenciaRepository.save(asistencia));
    }

    private void registrarCambio(Asistencia asistencia, String campo, Object anterior, Object nuevo, Usuario modificador) {
        String strAnterior = anterior != null ? anterior.toString() : null;
        String strNuevo = nuevo != null ? nuevo.toString() : null;

        if (!Objects.equals(strAnterior, strNuevo)) {
            AsistenciaHistorial historial = new AsistenciaHistorial();
            historial.setAsistencia(asistencia);
            historial.setCampoModificado(campo);
            historial.setValorAnterior(strAnterior);
            historial.setValorNuevo(strNuevo);
            historial.setModificadoPor(modificador);
            historialRepository.save(historial);
        }
    }

    @Override
    public void eliminar(UUID id) {
        Asistencia asistencia = buscarPorId(id);
        asistencia.setActivo(false);
        asistenciaRepository.save(asistencia);
    }

    private void calcularMinutosTrabajados(Asistencia asistencia) {
        if (asistencia.getHoraEntrada() != null && asistencia.getHoraSalida() != null) {
            Duration duracion = Duration.between(asistencia.getHoraEntrada(), asistencia.getHoraSalida());
            long minutos = duracion.toMinutes();
            asistencia.setMinutosTrabajados((int) Math.max(0, minutos));
        } else {
            asistencia.setMinutosTrabajados(0);
        }
    }

    private Asistencia buscarPorId(UUID id) {
        return asistenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Asistencia no encontrada con ID: " + id));
    }

    private AsistenciaDTO convertirADTO(Asistencia asistencia) {
        AsistenciaDTO dto = new AsistenciaDTO();
        dto.setId(asistencia.getId());
        dto.setFecha(asistencia.getFecha());
        dto.setHoraEntrada(asistencia.getHoraEntrada());
        dto.setHoraSalida(asistencia.getHoraSalida());
        dto.setMinutosTrabajados(asistencia.getMinutosTrabajados());
        dto.setEstado(asistencia.getEstado());
        dto.setObservacion(asistencia.getObservacion());

        if (asistencia.getPracticante() != null) {
            dto.setPracticanteId(asistencia.getPracticante().getId());
            if (asistencia.getPracticante().getUsuario() != null) {
                dto.setPracticanteNombre(asistencia.getPracticante().getUsuario().getNombre() + " " +
                        asistencia.getPracticante().getUsuario().getApellido());
            }
        }

        if (asistencia.getRegistradoPor() != null) {
            dto.setRegistradoPorNombre(asistencia.getRegistradoPor().getNombre() + " " +
                    asistencia.getRegistradoPor().getApellido());
        }

        return dto;
    }
}