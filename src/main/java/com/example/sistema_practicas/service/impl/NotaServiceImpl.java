package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.NotaBulkDTO;
import com.example.sistema_practicas.dto.NotaDTO;
import com.example.sistema_practicas.entity.CriterioEvaluacion;
import com.example.sistema_practicas.entity.Evaluacion;
import com.example.sistema_practicas.entity.Nota;
import com.example.sistema_practicas.repository.CriterioEvaluacionRepository;
import com.example.sistema_practicas.repository.EvaluacionRepository;
import com.example.sistema_practicas.repository.NotaRepository;
import com.example.sistema_practicas.service.NotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class NotaServiceImpl implements NotaService {

    private final NotaRepository notaRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final CriterioEvaluacionRepository criterioRepository;
    private static final BigDecimal NOTA_MAXIMA = BigDecimal.valueOf(20);

    @Override
    @Transactional(readOnly = true)
    public List<NotaDTO> listarPorEvaluacion(UUID evaluacionId) {
        if (!evaluacionRepository.existsById(evaluacionId)) {
            throw new IllegalArgumentException("Evaluación no encontrada con ID: " + evaluacionId);
        }
        return notaRepository.findByEvaluacionId(evaluacionId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NotaDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    private void validarPuntaje(BigDecimal puntaje) {
        if (puntaje == null) {
            throw new IllegalArgumentException("El puntaje es obligatorio");
        }
        if (puntaje.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El puntaje no puede ser negativo");
        }
        if (puntaje.compareTo(NOTA_MAXIMA) > 0) {
            throw new IllegalArgumentException("El puntaje no puede superar la nota máxima de 20");
        }
    }

    @Override
    public NotaDTO crear(UUID evaluacionId, NotaDTO dto) {
        Evaluacion evaluacion = evaluacionRepository.findById(evaluacionId)
                .orElseThrow(() -> new IllegalArgumentException("Evaluación no encontrada"));

        if (notaRepository.existsByEvaluacionIdAndCriterioId(evaluacionId, dto.getCriterioId())) {
            throw new IllegalArgumentException(
                    "Ya existe una nota para ese criterio en esta evaluación");
        }

        CriterioEvaluacion criterio = criterioRepository.findById(dto.getCriterioId())
                .orElseThrow(() -> new IllegalArgumentException("Criterio no encontrado"));

        if (Boolean.FALSE.equals(criterio.getActivo())) {
            throw new IllegalArgumentException("No se puede calificar un criterio inactivo");
        }

        if (criterio.getPeso() == null) {
            throw new IllegalArgumentException(
                    "No se puede calificar un criterio de agrupación (sin peso): " + criterio.getNombre());
        }

        validarPuntaje(dto.getPuntaje());

        Nota nota = new Nota();
        nota.setEvaluacion(evaluacion);
        nota.setCriterio(criterio);
        nota.setPuntaje(dto.getPuntaje().setScale(2, RoundingMode.HALF_UP));
        // Snapshot del peso del criterio en este momento (no se toca después)
        nota.setPesoAplicado(criterio.getPeso().setScale(2, RoundingMode.HALF_UP));

        return convertirADTO(notaRepository.save(nota));
    }

    @Override
    public NotaDTO actualizar(UUID id, NotaDTO dto) {
        Nota nota = buscarPorId(id);

        // No se permite mover una nota a otra evaluación ni a otro criterio.
        // Si necesitas eso, elimínala y créala de nuevo — es más limpio.
        if (dto.getCriterioId() != null
                && !dto.getCriterioId().equals(nota.getCriterio().getId())) {
            throw new IllegalArgumentException(
                    "No se puede cambiar el criterio de una nota existente. Elimínala y créala de nuevo.");
        }

        if (dto.getPuntaje() == null) {
            throw new IllegalArgumentException("El puntaje es obligatorio");
        }

        validarPuntaje(dto.getPuntaje());

        nota.setPuntaje(dto.getPuntaje().setScale(2, RoundingMode.HALF_UP));

        return convertirADTO(notaRepository.save(nota));
    }

    @Override
    public List<NotaDTO> guardarBulk(NotaBulkDTO dto) {
        Evaluacion evaluacion = evaluacionRepository.findById(dto.getEvaluacionId())
                .orElseThrow(() -> new IllegalArgumentException("Evaluación no encontrada"));

        if (evaluacion.getPeriodo() != null
                && Boolean.FALSE.equals(evaluacion.getPeriodo().getActivo())) {
            throw new IllegalArgumentException(
                    "No se puede calificar: el período está inactivo (cerrado)."
            );
        }

        List<Nota> resultado = new ArrayList<>();

        for (NotaBulkDTO.NotaItemDTO item : dto.getItems()) {
            CriterioEvaluacion criterio = criterioRepository.findById(item.getCriterioId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Criterio no encontrado: " + item.getCriterioId()));

            if (Boolean.FALSE.equals(criterio.getActivo())) {
                throw new IllegalArgumentException(
                        "Criterio inactivo: " + criterio.getNombre());
            }

            if (criterio.getPeso() == null) {
                continue;
            }

            validarPuntaje(item.getPuntaje());

            Nota nota = notaRepository
                    .findByEvaluacionIdAndCriterioId(dto.getEvaluacionId(), item.getCriterioId())
                    .orElseGet(Nota::new);

            nota.setEvaluacion(evaluacion);
            nota.setCriterio(criterio);
            nota.setPuntaje(item.getPuntaje().setScale(2, RoundingMode.HALF_UP));
            if (nota.getPesoAplicado() == null) {
                nota.setPesoAplicado(criterio.getPeso().setScale(2, RoundingMode.HALF_UP));
            }

            resultado.add(notaRepository.save(nota));
        }

        return resultado.stream().map(this::convertirADTO).toList();
    }

    @Override
    public void eliminar(UUID id) {
        Nota nota = buscarPorId(id);
        notaRepository.delete(nota);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calcularPromedio(UUID evaluacionId) {
        List<Nota> notas = notaRepository.findByEvaluacionId(evaluacionId);
        if (notas.isEmpty()) return BigDecimal.ZERO;

        BigDecimal sumaPonderada = BigDecimal.ZERO;
        for (Nota n : notas) {
            BigDecimal peso = n.getPesoAplicado() != null ? n.getPesoAplicado() : n.getCriterio().getPeso();
            // (nota * peso / 100)
            sumaPonderada = sumaPonderada.add(
                    n.getPuntaje().multiply(peso).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
            );
        }

        return sumaPonderada.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calcularPromedioGeneralPracticante(UUID practicanteId) {
        BigDecimal sumPonderada = BigDecimal.ZERO;
        BigDecimal sumPeso      = BigDecimal.ZERO;

        List<Nota> notas = notaRepository.findByPracticanteIdAndEvaluacionCompletada(practicanteId);
        for (Nota n : notas) {
            BigDecimal peso = n.getPesoAplicado() != null
                    ? n.getPesoAplicado()
                    : n.getCriterio().getPeso();
            if (peso == null) continue;
            sumPonderada = sumPonderada.add(n.getPuntaje().multiply(peso));
            sumPeso      = sumPeso.add(peso);
        }

        if (sumPeso.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return sumPonderada.divide(sumPeso, 2, RoundingMode.HALF_UP);
    }

    private Nota buscarPorId(UUID id) {
        return notaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nota no encontrada con ID: " + id));
    }

    private NotaDTO convertirADTO(Nota nota) {
        NotaDTO dto = new NotaDTO();
        dto.setId(nota.getId());
        dto.setPuntaje(nota.getPuntaje());
        dto.setPesoAplicado(nota.getPesoAplicado());
        dto.setCreatedAt(nota.getCreatedAt());
        dto.setUpdatedAt(nota.getUpdatedAt());

        if (nota.getEvaluacion() != null) {
            dto.setEvaluacionId(nota.getEvaluacion().getId());
        }
        if (nota.getCriterio() != null) {
            dto.setCriterioId(nota.getCriterio().getId());
            dto.setCriterioNombre(nota.getCriterio().getNombre());
            dto.setCriterioPeso(nota.getCriterio().getPeso());
        }

        return dto;
    }
}