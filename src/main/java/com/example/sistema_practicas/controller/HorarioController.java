package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.HorarioDTO;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.HorarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/horarios")
@RequiredArgsConstructor
public class HorarioController {

    private final HorarioService horarioService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<HorarioDTO>> listarTodos() {
        return ResponseEntity.ok(horarioService.listarTodos());
    }

    @GetMapping("/practicante/{practicanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<List<HorarioDTO>> listarPorPracticante(
            @PathVariable UUID practicanteId) {
        return ResponseEntity.ok(horarioService.listarPorPracticante(practicanteId));
    }

    @GetMapping("/practicante/{practicanteId}/activos")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<List<HorarioDTO>> listarActivosPorPracticante(
            @PathVariable UUID practicanteId) {
        return ResponseEntity.ok(horarioService.listarActivosPorPracticante(practicanteId));
    }

    @GetMapping("/practicante/{practicanteId}/hoy")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<List<HorarioDTO>> listarHoyPorPracticante(
            @PathVariable UUID practicanteId) {
        return ResponseEntity.ok(horarioService.listarHoyPorPracticante(practicanteId));
    }

    @GetMapping("/mis-horarios")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<List<HorarioDTO>> misHorarios(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(horarioService.listarMisHorarios(userDetails.getId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<HorarioDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(horarioService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<HorarioDTO> crear(@Valid @RequestBody HorarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(horarioService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<HorarioDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody HorarioDTO dto) {
        return ResponseEntity.ok(horarioService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        horarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mis-horarios/hoy")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<List<HorarioDTO>> misHorariosHoy(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(horarioService.listarMisHorariosHoy(userDetails.getId()));
    }
}