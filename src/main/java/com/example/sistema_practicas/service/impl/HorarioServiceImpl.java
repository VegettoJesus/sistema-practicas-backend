package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.HorarioDTO;
import com.example.sistema_practicas.entity.Horario;
import com.example.sistema_practicas.entity.Practicante;
import com.example.sistema_practicas.repository.HorarioRepository;
import com.example.sistema_practicas.repository.PracticanteRepository;
import com.example.sistema_practicas.service.HorarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class HorarioServiceImpl implements HorarioService {

    private final HorarioRepository horarioRepository;
    private final PracticanteRepository practicanteRepository;

    @Override
    @Transactional(readOnly = true)
    public List<HorarioDTO> listarTodos() {
        return horarioRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioDTO> listarPorPracticante(UUID practicanteId) {
        if (!practicanteRepository.existsById(practicanteId)) {
            throw new IllegalArgumentException("Practicante no encontrado con ID: " + practicanteId);
        }
        return horarioRepository
                .findByPracticanteIdOrderByDiaSemanaAscHoraInicioAsc(practicanteId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioDTO> listarActivosPorPracticante(UUID practicanteId) {
        return horarioRepository
                .findByPracticanteIdAndActivoTrueOrderByDiaSemanaAscHoraInicioAsc(practicanteId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioDTO> listarMisHorarios(UUID usuarioId) {
        Practicante practicante = practicanteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró perfil de practicante para este usuario"));
        return listarActivosPorPracticante(practicante.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioDTO> listarHoyPorPracticante(UUID practicanteId) {
        LocalDate hoy = LocalDate.now();
        int diaSemana = hoy.getDayOfWeek().getValue(); // 1=Lunes ... 7=Domingo (ISO)
        return horarioRepository.findVigentesHoy(practicanteId, diaSemana, hoy).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public HorarioDTO crear(HorarioDTO dto) {
        Practicante practicante = practicanteRepository.findById(dto.getPracticanteId())
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        validarReglas(dto, null);

        Horario horario = new Horario();
        horario.setPracticante(practicante);
        mapearDatos(horario, dto);

        return convertirADTO(horarioRepository.save(horario));
    }

    @Override
    public HorarioDTO actualizar(UUID id, HorarioDTO dto) {
        Horario horario = buscarPorId(id);

        // Si el DTO no envía practicanteId, conservamos el actual
        UUID practicanteId = dto.getPracticanteId() != null
                ? dto.getPracticanteId()
                : (horario.getPracticante() != null ? horario.getPracticante().getId() : null);

        if (practicanteId == null) {
            throw new IllegalArgumentException("El practicante es obligatorio");
        }

        if (!practicanteId.equals(horario.getPracticante() != null
                ? horario.getPracticante().getId() : null)) {
            Practicante nuevo = practicanteRepository.findById(practicanteId)
                    .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));
            horario.setPracticante(nuevo);
        }

        dto.setPracticanteId(practicanteId);
        validarReglas(dto, id);
        mapearDatos(horario, dto);

        return convertirADTO(horarioRepository.save(horario));
    }

    @Override
    public void eliminar(UUID id) {
        Horario horario = buscarPorId(id);
        // Baja lógica: conserva historial de horarios
        horario.setActivo(false);
        horarioRepository.save(horario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioDTO> listarMisHorariosHoy(UUID usuarioId) {
        Practicante p = practicanteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró perfil de practicante para este usuario"));
        return listarHoyPorPracticante(p.getId());
    }

    private void validarReglas(HorarioDTO dto, UUID idActual) {
        if (dto.getHoraInicio() == null || dto.getHoraFin() == null) {
            throw new IllegalArgumentException("Las horas de inicio y fin son obligatorias");
        }
        if (!dto.getHoraInicio().isBefore(dto.getHoraFin())) {
            throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora de fin");
        }

        if (dto.getVigenteDesde() == null) {
            throw new IllegalArgumentException("La fecha de vigencia desde es obligatoria");
        }
        if (dto.getVigenteHasta() != null
                && dto.getVigenteHasta().isBefore(dto.getVigenteDesde())) {
            throw new IllegalArgumentException(
                    "La fecha de vigencia hasta no puede ser anterior a la de inicio");
        }

        // Si el horario se está creando/actualizando como activo, validar solapamiento
        boolean seVaAActivar = dto.getActivo() == null || Boolean.TRUE.equals(dto.getActivo());
        if (seVaAActivar) {
            validarSolapamiento(dto, idActual);
        }
    }

    /**
     * Detecta solapamiento de horas Y fechas contra los demás horarios activos del
     * mismo practicante en el mismo día.
     */
    private void validarSolapamiento(HorarioDTO dto, UUID idActual) {
        List<Horario> candidatos = horarioRepository
                .findActivosByPracticanteAndDia(dto.getPracticanteId(), dto.getDiaSemana());

        LocalDate nuevoDesde = dto.getVigenteDesde();
        LocalDate nuevoHasta = dto.getVigenteHasta() != null
                ? dto.getVigenteHasta() : LocalDate.MAX;

        for (Horario existente : candidatos) {
            if (idActual != null && idActual.equals(existente.getId())) {
                continue; // no compararse consigo mismo al actualizar
            }

            LocalDate existDesde = existente.getVigenteDesde();
            LocalDate existHasta = existente.getVigenteHasta() != null
                    ? existente.getVigenteHasta() : LocalDate.MAX;

            // ¿Se cruzan en fechas? (rangos inclusivos)
            boolean fechasSolapan = !nuevoDesde.isAfter(existHasta)
                    && !existDesde.isAfter(nuevoHasta);
            if (!fechasSolapan) continue;

            // ¿Se cruzan en horas? (intervalos semiabiertos [inicio, fin))
            boolean horasSolapan = dto.getHoraInicio().isBefore(existente.getHoraFin())
                    && existente.getHoraInicio().isBefore(dto.getHoraFin());

            if (horasSolapan) {
                throw new IllegalArgumentException(String.format(
                        "El horario se solapa con el existente (%s %s-%s, vigente %s a %s)",
                        nombreDia(existente.getDiaSemana()),
                        existente.getHoraInicio(),
                        existente.getHoraFin(),
                        existente.getVigenteDesde(),
                        existente.getVigenteHasta() != null
                                ? existente.getVigenteHasta() : "abierto"));
            }
        }
    }

    private void mapearDatos(Horario horario, HorarioDTO dto) {
        horario.setDiaSemana(dto.getDiaSemana());
        horario.setHoraInicio(dto.getHoraInicio());
        horario.setHoraFin(dto.getHoraFin());
        horario.setVigenteDesde(dto.getVigenteDesde());
        horario.setVigenteHasta(dto.getVigenteHasta());
        if (dto.getActivo() != null) {
            horario.setActivo(dto.getActivo());
        }
    }

    private Horario buscarPorId(UUID id) {
        return horarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Horario no encontrado con ID: " + id));
    }

    private String nombreDia(Integer dia) {
        return switch (dia) {
            case 1 -> "Lunes";
            case 2 -> "Martes";
            case 3 -> "Miércoles";
            case 4 -> "Jueves";
            case 5 -> "Viernes";
            case 6 -> "Sábado";
            case 7 -> "Domingo";
            default -> "Día " + dia;
        };
    }

    private HorarioDTO convertirADTO(Horario horario) {
        HorarioDTO dto = new HorarioDTO();
        dto.setId(horario.getId());
        dto.setDiaSemana(horario.getDiaSemana());
        dto.setHoraInicio(horario.getHoraInicio());
        dto.setHoraFin(horario.getHoraFin());
        dto.setVigenteDesde(horario.getVigenteDesde());
        dto.setVigenteHasta(horario.getVigenteHasta());
        dto.setActivo(horario.getActivo());
        dto.setCreatedAt(horario.getCreatedAt());
        dto.setUpdatedAt(horario.getUpdatedAt());

        if (horario.getPracticante() != null) {
            dto.setPracticanteId(horario.getPracticante().getId());
            if (horario.getPracticante().getUsuario() != null) {
                dto.setPracticanteNombre(
                        horario.getPracticante().getUsuario().getNombre() + " " +
                                horario.getPracticante().getUsuario().getApellido());
            }
        }

        return dto;
    }
}