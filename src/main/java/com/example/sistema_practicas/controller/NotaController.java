package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.NotaBulkDTO;
import com.example.sistema_practicas.dto.NotaDTO;
import com.example.sistema_practicas.entity.Practicante;
import com.example.sistema_practicas.repository.PracticanteRepository;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.NotaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class NotaController {

    private final NotaService notaService;
    private final PracticanteRepository practicanteRepository;

    @GetMapping("/api/evaluaciones/{evaluacionId}/notas")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<List<NotaDTO>> listarPorEvaluacion(
            @PathVariable UUID evaluacionId) {
        return ResponseEntity.ok(notaService.listarPorEvaluacion(evaluacionId));
    }

    @PostMapping("/api/evaluaciones/{evaluacionId}/notas")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<NotaDTO> crear(
            @PathVariable UUID evaluacionId,
            @Valid @RequestBody NotaDTO dto) {
        dto.setEvaluacionId(evaluacionId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notaService.crear(evaluacionId, dto));
    }

    @PostMapping("/api/evaluaciones/{evaluacionId}/notas/bulk")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<NotaDTO>> guardarBulk(
            @PathVariable UUID evaluacionId,
            @Valid @RequestBody NotaBulkDTO dto) {
        dto.setEvaluacionId(evaluacionId);
        return ResponseEntity.ok(notaService.guardarBulk(dto));
    }

    @GetMapping("/api/evaluaciones/{evaluacionId}/notas/promedio")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<BigDecimal> promedio(@PathVariable UUID evaluacionId) {
        return ResponseEntity.ok(notaService.calcularPromedio(evaluacionId));
    }

    @GetMapping("/api/notas/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<NotaDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(notaService.obtenerPorId(id));
    }

    @PutMapping("/api/notas/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<NotaDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody NotaDTO dto) {
        return ResponseEntity.ok(notaService.actualizar(id, dto));
    }

    @DeleteMapping("/api/notas/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        notaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/practicantes/{practicanteId}/promedio-general")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<BigDecimal> promedioGeneralPracticante(
            @PathVariable UUID practicanteId) {
        return ResponseEntity.ok(notaService.calcularPromedioGeneralPracticante(practicanteId));
    }

    @GetMapping("/api/notas/mi-promedio")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<BigDecimal> miPromedio(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Practicante p = practicanteRepository.findByUsuarioId(userDetails.getId())
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));
        return ResponseEntity.ok(notaService.calcularPromedioGeneralPracticante(p.getId()));
    }
}