package com.example.sistema_practicas.service;

import com.example.sistema_practicas.entity.Asistencia;
import com.example.sistema_practicas.entity.Feriado;
import com.example.sistema_practicas.entity.Horario;
import com.example.sistema_practicas.entity.HorarioExcepcion;
import com.example.sistema_practicas.entity.Practicante;
import com.example.sistema_practicas.repository.AsistenciaRepository;
import com.example.sistema_practicas.repository.FeriadoRepository;
import com.example.sistema_practicas.repository.HorarioExcepcionRepository;
import com.example.sistema_practicas.repository.HorarioRepository;
import com.example.sistema_practicas.repository.PracticanteRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AsistenciaFaltaScheduler {

    private static final Logger log = LoggerFactory.getLogger(AsistenciaFaltaScheduler.class);

    private final AsistenciaRepository asistenciaRepository;
    private final PracticanteRepository practicanteRepository;
    private final HorarioRepository horarioRepository;
    private final HorarioExcepcionRepository excepcionRepository;
    private final FeriadoRepository feriadoRepository;

    /**
     * Corre todos los días a las 00:30 AM.
     */
    @Scheduled(cron = "0 30 0 * * *")
    @Transactional
    public void registrarFaltasDelDiaAnterior() {
        LocalDate ayer = LocalDate.now().minusDays(1);
        log.info("Scheduler faltas: procesando {}", ayer);

        List<Practicante> practicantes = practicanteRepository.findAll().stream()
                .filter(p -> "ACTIVO".equalsIgnoreCase(p.getEstado()))
                .filter(p -> p.getFechaInicio() != null && p.getFechaFin() != null)
                .filter(p -> !ayer.isBefore(p.getFechaInicio()) && !ayer.isAfter(p.getFechaFin()))
                .toList();

        int creadas = 0;

        for (Practicante p : practicantes) {
            // Ya tiene registro (PRESENTE / TARDE / TARDANZA / FALTA / JUSTIFICADO)
            if (asistenciaRepository.existsByPracticanteIdAndFechaAndActivoTrue(p.getId(), ayer)) {
                continue;
            }

            // ¿Feriado?
            if (esFeriado(ayer)) continue;

            // ¿Excepción de tipo VACACIONES/LIBRE/PERMISO?
            Optional<HorarioExcepcion> ex = excepcionRepository
                    .findActivaPorFecha(p.getId(), ayer);
            if (ex.isPresent()) {
                String tipo = ex.get().getTipo() != null
                        ? ex.get().getTipo().toUpperCase() : "";
                if (List.of("VACACIONES", "LIBRE", "PERMISO").contains(tipo)) {
                    continue;
                }
            }

            // ¿Tenía horario vigente ese día?
            int diaSemana = ayer.getDayOfWeek().getValue();
            List<Horario> horariosDia = horarioRepository
                    .findVigentesHoy(p.getId(), diaSemana, ayer);
            if (horariosDia.isEmpty()) continue;

            // Crear FALTA
            Asistencia falta = new Asistencia();
            falta.setPracticante(p);
            falta.setFecha(ayer);
            falta.setEstado("FALTA");
            falta.setObservacion("Falta registrada automáticamente por el sistema");
            asistenciaRepository.save(falta);
            creadas++;
        }

        log.info("Scheduler faltas: {} faltas creadas para {}", creadas, ayer);
    }

    private boolean esFeriado(LocalDate fecha) {
        return feriadoRepository.findAll().stream()
                .filter(f -> Boolean.TRUE.equals(f.getActivo()))
                .anyMatch(f -> {
                    if (Boolean.TRUE.equals(f.getRecurrente())) {
                        return f.getMes() != null && f.getDia() != null
                                && f.getMes() == fecha.getMonthValue()
                                && f.getDia() == fecha.getDayOfMonth();
                    }
                    return f.getFecha() != null && f.getFecha().equals(fecha);
                });
    }
}