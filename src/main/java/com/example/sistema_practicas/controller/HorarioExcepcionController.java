package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.HorarioExcepcionDTO;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.HorarioExcepcionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/horarios-excepciones")
@RequiredArgsConstructor
public class HorarioExcepcionController {

    private final HorarioExcepcionService excepcionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<HorarioExcepcionDTO>> listarTodos() {
        return ResponseEntity.ok(excepcionService.listarTodos());
    }

    @GetMapping("/practicante/{practicanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<List<HorarioExcepcionDTO>> listarPorPracticante(
            @PathVariable UUID practicanteId) {
        return ResponseEntity.ok(excepcionService.listarPorPracticante(practicanteId));
    }

    @GetMapping("/practicante/{practicanteId}/activas")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<List<HorarioExcepcionDTO>> listarActivasPorPracticante(
            @PathVariable UUID practicanteId) {
        return ResponseEntity.ok(excepcionService.listarActivasPorPracticante(practicanteId));
    }

    @GetMapping("/practicante/{practicanteId}/rango")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<List<HorarioExcepcionDTO>> listarEnRango(
            @PathVariable UUID practicanteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(excepcionService.listarEnRango(practicanteId, desde, hasta));
    }

    @GetMapping("/mis-excepciones")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<List<HorarioExcepcionDTO>> misExcepciones(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(excepcionService.listarMisExcepciones(userDetails.getId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<HorarioExcepcionDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(excepcionService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<HorarioExcepcionDTO> crear(
            @Valid @RequestBody HorarioExcepcionDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(excepcionService.crear(dto, userDetails.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<HorarioExcepcionDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody HorarioExcepcionDTO dto) {
        return ResponseEntity.ok(excepcionService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        excepcionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mis-excepciones/hoy")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<HorarioExcepcionDTO> miExcepcionHoy(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(excepcionService.obtenerMiExcepcionHoy(userDetails.getId()));
    }
}