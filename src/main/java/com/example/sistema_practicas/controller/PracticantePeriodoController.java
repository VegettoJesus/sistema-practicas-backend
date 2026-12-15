package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.PracticantePeriodoDTO;
import com.example.sistema_practicas.service.PracticantePeriodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/practicante-periodos")
@RequiredArgsConstructor
public class PracticantePeriodoController {

    private final PracticantePeriodoService practicantePeriodoService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<PracticantePeriodoDTO>> listarTodos() {
        return ResponseEntity.ok(practicantePeriodoService.listarTodos());
    }

    @GetMapping("/practicante/{practicanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<PracticantePeriodoDTO>> listarPorPracticante(
            @PathVariable UUID practicanteId) {
        return ResponseEntity.ok(practicantePeriodoService.listarPorPracticante(practicanteId));
    }

    @GetMapping("/periodo/{periodoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<PracticantePeriodoDTO>> listarPorPeriodo(
            @PathVariable UUID periodoId) {
        return ResponseEntity.ok(practicantePeriodoService.listarPorPeriodo(periodoId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<PracticantePeriodoDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(practicantePeriodoService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<PracticantePeriodoDTO> asignar(
            @Valid @RequestBody PracticantePeriodoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(practicantePeriodoService.asignar(dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<Void> desasignar(@PathVariable UUID id) {
        practicantePeriodoService.desasignar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/practicante/{practicanteId}/periodo/{periodoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<Void> desasignarPorPar(
            @PathVariable UUID practicanteId,
            @PathVariable UUID periodoId) {
        practicantePeriodoService.desasignarPorPar(practicanteId, periodoId);
        return ResponseEntity.noContent().build();
    }
}