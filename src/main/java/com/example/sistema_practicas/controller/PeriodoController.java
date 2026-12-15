package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.PeriodoDTO;
import com.example.sistema_practicas.service.PeriodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/periodos")
@RequiredArgsConstructor
public class PeriodoController {

    private final PeriodoService periodoService;

    @GetMapping
    public ResponseEntity<List<PeriodoDTO>> listarTodos() {
        return ResponseEntity.ok(periodoService.listarTodos());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<PeriodoDTO>> listarActivos() {
        return ResponseEntity.ok(periodoService.listarActivos());
    }

    @GetMapping("/actual")
    public ResponseEntity<PeriodoDTO> obtenerActual() {
        return ResponseEntity.ok(periodoService.obtenerActual());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PeriodoDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(periodoService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<PeriodoDTO> crear(@Valid @RequestBody PeriodoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(periodoService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<PeriodoDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody PeriodoDTO dto
    ) {
        return ResponseEntity.ok(periodoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        periodoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}