package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.AsistenciaDTO;
import com.example.sistema_practicas.dto.AsistenciaPreviewDTO;
import com.example.sistema_practicas.entity.Asistencia;
import com.example.sistema_practicas.entity.AsistenciaHistorial;
import com.example.sistema_practicas.entity.Practicante;
import com.example.sistema_practicas.entity.Usuario;
import com.example.sistema_practicas.repository.*;
import com.example.sistema_practicas.service.AsistenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.sistema_practicas.dto.ResumenPracticanteDTO;
import com.example.sistema_practicas.entity.Feriado;
import com.example.sistema_practicas.entity.Horario;
import com.example.sistema_practicas.entity.HorarioExcepcion;
import com.example.sistema_practicas.repository.FeriadoRepository;
import com.example.sistema_practicas.repository.HorarioExcepcionRepository;
import com.example.sistema_practicas.repository.HorarioRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class AsistenciaServiceImpl implements AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final PracticanteRepository practicanteRepository;
    private final UsuarioRepository usuarioRepository;
    private final AsistenciaHistorialRepository historialRepository;
    private final JustificacionRepository justificacionRepository;
    private final HorarioRepository horarioRepository;
    private final HorarioExcepcionRepository excepcionRepository;
    private final FeriadoRepository feriadoRepository;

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

        if ("FALTA".equalsIgnoreCase(dto.getEstado())) {
            int diaSemana = dto.getFecha().getDayOfWeek().getValue();
            List<Horario> horariosDia = horarioRepository.findVigentesHoy(
                    dto.getPracticanteId(), diaSemana, dto.getFecha());
            if (horariosDia.isEmpty()) {
                throw new IllegalArgumentException(
                        "No se puede registrar FALTA en un día sin horario vigente (" +
                                dto.getFecha() + ").");
            }
            if (esFeriado(dto.getFecha())) {
                throw new IllegalArgumentException(
                        "No se puede registrar FALTA en un día feriado (" + dto.getFecha() + ").");
            }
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

        registrarCambio(asistencia, "Hora Entrada", asistencia.getHoraEntrada(), dto.getHoraEntrada(), modificador);
        registrarCambio(asistencia, "Hora Salida", asistencia.getHoraSalida(), dto.getHoraSalida(), modificador);
        registrarCambio(asistencia, "Estado", asistencia.getEstado(), dto.getEstado(), modificador);
        registrarCambio(asistencia, "Observación", asistencia.getObservacion(), dto.getObservacion(), modificador);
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

    @Override
    @Transactional(readOnly = true)
    public AsistenciaDTO obtenerAsistenciaHoy(UUID usuarioId) {
        Practicante practicante = practicanteRepository.findByUsuario_Id(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        return asistenciaRepository
                .findByPracticante_IdAndFecha(practicante.getId(), LocalDate.now())
                .map(this::convertirADTO)
                .orElse(null);
    }

    @Override
    @Transactional
    public AsistenciaDTO marcarAsistenciaHoy(UUID usuarioId) {
        Practicante practicante = practicanteRepository.findByUsuario_Id(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        LocalDate hoy = LocalDate.now();
        LocalTime ahora = LocalTime.now().withNano(0);
        Asistencia existente = asistenciaRepository
                .findByPracticante_IdAndFecha(practicante.getId(), hoy)
                .orElse(null);

        if (existente != null) {

            if ("FALTA".equalsIgnoreCase(existente.getEstado())) {
                throw new IllegalStateException(
                        "Hoy ya fue registrado como falta. Contacta con tu supervisor.");
            }

            if (existente.getHoraSalida() != null) {
                throw new IllegalStateException(
                        "Ya registraste tu salida el día de hoy. Vuelve mañana.");
            }

            existente.setHoraSalida(ahora);
            long minutos = Duration.between(existente.getHoraEntrada(), ahora).toMinutes();
            existente.setMinutosTrabajados((int) Math.max(minutos, 0));
            return convertirADTO(asistenciaRepository.save(existente));
        }

        DiaInfo dia = validarYResolverDiaLaboral(practicante.getId(), hoy);
        LocalTime horarioInicio = dia.horaInicio();
        LocalTime horarioFin    = dia.horaFin();

        LocalTime ventanaAntes     = horarioInicio.minusMinutes(5);
        LocalTime ventanaTolerancia = horarioInicio.plusMinutes(5);

        if (ahora.isBefore(ventanaAntes)) {
            throw new IllegalStateException(
                    "Aún no puedes registrar tu entrada. Podrás hacerlo desde las "
                            + ventanaAntes + ".");
        }

        if (!ahora.isBefore(horarioFin)) {
            throw new IllegalStateException(
                    "Ya pasó tu hora de salida (" + horarioFin + "). " +
                            "No puedes registrar entrada hoy; el día se considerará falta. " +
                            "Si necesitas justificar, contacta con tu supervisor.");
        }

        Asistencia asistencia = new Asistencia();
        asistencia.setPracticante(practicante);
        asistencia.setFecha(hoy);
        asistencia.setHoraEntrada(ahora);
        asistencia.setEstado(ahora.isAfter(ventanaTolerancia) ? "TARDE" : "PRESENTE");

        return convertirADTO(asistenciaRepository.save(asistencia));
    }

    private DiaInfo validarYResolverDiaLaboral(UUID practicanteId, LocalDate hoy) {
        Optional<HorarioExcepcion> ex = excepcionRepository
                .findActivaPorFecha(practicanteId, hoy);

        if (ex.isPresent()) {
            HorarioExcepcion e = ex.get();
            String tipo = e.getTipo() != null ? e.getTipo().toUpperCase() : "";
            switch (tipo) {
                case "CAMBIO_HORARIO", "HORARIO_ESPECIAL" -> {
                    if (e.getHoraInicio() == null || e.getHoraFin() == null) {
                        throw new IllegalStateException(
                                "La excepción de hoy no tiene horas definidas.");
                    }
                    return new DiaInfo(
                            minutesBetween(e.getHoraInicio(), e.getHoraFin()),
                            e.getHoraInicio(),
                            e.getHoraFin());
                }
                case "VACACIONES", "LIBRE", "PERMISO" -> throw new IllegalStateException(
                        "Hoy tienes un día de tipo " + tipo + ". No puedes registrar asistencia.");
                default -> throw new IllegalStateException(
                        "Tipo de excepción no reconocido: " + tipo);
            }
        }

        if (esFeriado(hoy)) {
            throw new IllegalStateException(
                    "Hoy es feriado. No necesitas registrar asistencia.");
        }

        int diaSemana = hoy.getDayOfWeek().getValue(); // 1=Lunes … 7=Domingo
        List<Horario> horariosHoy = horarioRepository.findVigentesHoy(
                practicanteId, diaSemana, hoy);

        if (horariosHoy.isEmpty()) {
            throw new IllegalStateException(
                    "No tienes horario activo para hoy. No puedes registrar asistencia.");
        }

        LocalTime inicio = horariosHoy.stream()
                .map(Horario::getHoraInicio)
                .min(LocalTime::compareTo)
                .orElseThrow();

        LocalTime fin = horariosHoy.stream()
                .map(Horario::getHoraFin)
                .max(LocalTime::compareTo)
                .orElseThrow();

        long totalMin = horariosHoy.stream()
                .mapToLong(h -> minutesBetween(h.getHoraInicio(), h.getHoraFin()))
                .sum();

        return new DiaInfo(totalMin, inicio, fin);
    }

    private record DiaInfo(long scheduledMin, LocalTime horaInicio, LocalTime horaFin) {}

    private DiaInfo analizarDia(LocalDate fecha,
                                List<Horario> horarios,
                                List<HorarioExcepcion> excepciones,
                                List<Feriado> feriados) {
        Optional<HorarioExcepcion> ex = excepciones.stream()
                .filter(e -> fecha.equals(e.getFecha()) && Boolean.TRUE.equals(e.getActivo()))
                .findFirst();

        if (ex.isPresent()) {
            HorarioExcepcion e = ex.get();
            String tipo = e.getTipo() != null ? e.getTipo().toUpperCase() : "";
            if (("CAMBIO_HORARIO".equals(tipo) || "HORARIO_ESPECIAL".equals(tipo))
                    && e.getHoraInicio() != null && e.getHoraFin() != null) {
                return new DiaInfo(
                        minutesBetween(e.getHoraInicio(), e.getHoraFin()),
                        e.getHoraInicio(),
                        e.getHoraFin());
            }
            // VACACIONES / LIBRE / PERMISO → 0 horas, no cuenta
            return new DiaInfo(0, null, null);
        }

        if (esFeriadoEn(fecha, feriados)) return new DiaInfo(0, null, null);

        int diaSemana = fecha.getDayOfWeek().getValue(); // 1=Lunes ... 7=Domingo
        long totalMin = 0;
        LocalTime earliestStart = null;
        LocalTime latestEnd = null;

        for (Horario h : horarios) {
            if (!Boolean.TRUE.equals(h.getActivo())) continue;
            if (!h.getDiaSemana().equals(diaSemana)) continue;
            if (fecha.isBefore(h.getVigenteDesde())) continue;
            if (h.getVigenteHasta() != null && fecha.isAfter(h.getVigenteHasta())) continue;

            totalMin += minutesBetween(h.getHoraInicio(), h.getHoraFin());
            if (earliestStart == null || h.getHoraInicio().isBefore(earliestStart)) {
                earliestStart = h.getHoraInicio();
            }
            if (latestEnd == null || h.getHoraFin().isAfter(latestEnd)) {
                latestEnd = h.getHoraFin();
            }
        }
        return new DiaInfo(totalMin, earliestStart, latestEnd);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenPracticanteDTO obtenerResumen(UUID usuarioId) {
        Practicante practicante = practicanteRepository.findByUsuario_Id(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        if (practicante.getFechaInicio() == null || practicante.getFechaFin() == null) {
            return new ResumenPracticanteDTO(
                    BigDecimal.ZERO, 0, 0, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        LocalDate inicio = practicante.getFechaInicio();
        LocalDate fin    = practicante.getFechaFin();
        LocalDate hoy    = LocalDate.now();
        LocalDate hasta  = hoy.isBefore(fin) ? hoy : fin;

        List<Asistencia> asistencias = asistenciaRepository
                .findByPracticanteIdAndFechaBetweenAndActivoTrue(practicante.getId(), inicio, fin);
        List<Horario> horarios = horarioRepository
                .findByPracticanteIdAndActivoTrueOrderByDiaSemanaAscHoraInicioAsc(practicante.getId());
        List<HorarioExcepcion> excepciones = excepcionRepository
                .findActivasEnRango(practicante.getId(), inicio, fin);
        List<Feriado> feriados = feriadoRepository.findAll().stream()
                .filter(f -> Boolean.TRUE.equals(f.getActivo()))
                .toList();

        Map<LocalDate, Asistencia> mapAsist = asistencias.stream()
                .collect(Collectors.toMap(Asistencia::getFecha, a -> a, (a, b) -> a));

        long diasPeriodo = 0;
        long horasObjetivoMin = 0;
        for (LocalDate fecha = inicio; !fecha.isAfter(fin); fecha = fecha.plusDays(1)) {
            DiaInfo info = analizarDia(fecha, horarios, excepciones, feriados);
            if (info.scheduledMin() > 0) {
                diasPeriodo++;
                horasObjetivoMin += info.scheduledMin();
            }
        }

        int diasCompletados = 0;
        int faltas = 0;
        long pendingMin = 0;
        long excessMin = 0;

        for (LocalDate fecha = inicio; !fecha.isAfter(hasta); fecha = fecha.plusDays(1)) {
            DiaInfo info = analizarDia(fecha, horarios, excepciones, feriados);
            if (info.scheduledMin() <= 0) continue;

            Asistencia asist = mapAsist.get(fecha);

            if (asist == null) {
                if (fecha.isBefore(hoy)) {
                    faltas++;
                    pendingMin += info.scheduledMin();
                }
                continue;
            }

            String estado = asist.getEstado() != null ? asist.getEstado().toUpperCase() : "";
            LocalTime entrada = asist.getHoraEntrada();
            LocalTime salida  = asist.getHoraSalida();

            switch (estado) {
                case "JUSTIFICADO" -> diasCompletados++;
                case "FALTA" -> {
                    faltas++;
                    pendingMin += info.scheduledMin();
                }
                case "PRESENTE", "TARDE", "TARDANZA" -> {
                    diasCompletados++;

                    if (salida == null && fecha.isBefore(hoy)) {
                        pendingMin += info.scheduledMin();
                        break;
                    }

                    // Tardanza: solo si supera 5 min de tolerancia
                    if (entrada != null && info.horaInicio() != null) {
                        long diffInicio = Duration.between(info.horaInicio(), entrada).toMinutes();
                        if (diffInicio > 5) {
                            pendingMin += diffInicio;
                        }
                    }

                    // Salida: temprana suma pendiente, tardía suma exceso
                    if (salida != null && info.horaFin() != null) {
                        long diffFin = Duration.between(salida, info.horaFin()).toMinutes();
                        if (diffFin > 0) {
                            pendingMin += diffFin;              // salió antes
                        } else if (diffFin < 0) {
                            excessMin += Math.abs(diffFin);     // salió después
                        }
                    }
                }
            }
        }

        long sumWorked = asistencias.stream()
                .mapToLong(a -> a.getMinutosTrabajados() != null ? a.getMinutosTrabajados() : 0)
                .sum();

        BigDecimal totalHoras = BigDecimal.valueOf(sumWorked / 60.0)
                .setScale(1, RoundingMode.HALF_UP);
        BigDecimal horasObjetivo = BigDecimal.valueOf(horasObjetivoMin / 60.0)
                .setScale(1, RoundingMode.HALF_UP);
        long netPendingMin = Math.max(0, pendingMin - excessMin);
        BigDecimal horasPendientes = BigDecimal.valueOf(netPendingMin / 60.0)
                .setScale(1, RoundingMode.HALF_UP);

        int diasRestantes = (int) Math.max(0, diasPeriodo - diasCompletados);

        return new ResumenPracticanteDTO(
                totalHoras,
                (int) diasPeriodo,
                diasCompletados,
                diasRestantes,
                faltas,
                horasObjetivo,
                horasPendientes
        );
    }

    private long minutesBetween(LocalTime start, LocalTime end) {
        if (start == null || end == null) return 0;
        return Math.max(0, Duration.between(start, end).toMinutes());
    }

    private boolean esFeriado(LocalDate fecha) {
        return esFeriadoEn(fecha, feriadoRepository.findAll().stream()
                .filter(f -> Boolean.TRUE.equals(f.getActivo()))
                .toList());
    }

    private boolean esFeriadoEn(LocalDate fecha, List<Feriado> feriados) {
        for (Feriado f : feriados) {
            if (Boolean.TRUE.equals(f.getRecurrente())) {
                if (f.getMes() != null && f.getDia() != null
                        && f.getMes() == fecha.getMonthValue()
                        && f.getDia() == fecha.getDayOfMonth()) return true;
            } else {
                if (f.getFecha() != null && f.getFecha().equals(fecha)) return true;
            }
        }
        return false;
    }

    @Override
    @Transactional(readOnly = true)
    public AsistenciaPreviewDTO previewDesdeAsistencias(
            UUID practicanteId, LocalDate desde, LocalDate hasta) {

        List<Asistencia> asistencias = asistenciaRepository
                .findByPracticanteIdAndFechaBetween(practicanteId, desde, hasta);

        int p = 0, t = 0, j = 0, f = 0;

        for (Asistencia a : asistencias) {
            String estado = a.getEstado() == null ? "" : a.getEstado().toUpperCase();
            switch (estado) {
                case "PRESENTE"    -> p++;
                case "TARDE"       -> t++;
                case "JUSTIFICADO" -> j++;
                case "FALTA"       -> f++;
            }
        }

        int total = p + t + j + f;
        BigDecimal nota = BigDecimal.ZERO;

        if (total > 0) {
            // FÓRMULA: P=20, T=15, J=20, F=0
            BigDecimal sum =
                    BigDecimal.valueOf(p).multiply(BigDecimal.valueOf(20))
                            .add(BigDecimal.valueOf(t).multiply(BigDecimal.valueOf(15)))
                            .add(BigDecimal.valueOf(j).multiply(BigDecimal.valueOf(20)))
                            .add(BigDecimal.valueOf(f).multiply(BigDecimal.ZERO));

            nota = sum.divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
        }

        AsistenciaPreviewDTO out = new AsistenciaPreviewDTO();
        out.setTotalRegistros(total);
        out.setPresentes(p);
        out.setTardes(t);
        out.setJustificados(j);
        out.setFaltas(f);
        out.setNotaCalculada(nota);
        return out;
    }
}