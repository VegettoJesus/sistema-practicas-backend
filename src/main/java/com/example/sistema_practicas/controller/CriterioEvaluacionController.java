package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.CriterioEvaluacionDTO;
import com.example.sistema_practicas.service.CriterioEvaluacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/criterios-evaluacion")
@RequiredArgsConstructor
public class CriterioEvaluacionController {

    private final CriterioEvaluacionService criterioService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR', 'PRACTICANTE')")
    public ResponseEntity<List<CriterioEvaluacionDTO>> listarTodos() {
        return ResponseEntity.ok(criterioService.listarTodos());
    }

    @GetMapping("/area/{areaId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR', 'PRACTICANTE')")
    public ResponseEntity<List<CriterioEvaluacionDTO>> listarPorArea(@PathVariable UUID areaId) {
        return ResponseEntity.ok(criterioService.listarPorArea(areaId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR', 'PRACTICANTE')")
    public ResponseEntity<CriterioEvaluacionDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(criterioService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<CriterioEvaluacionDTO> crear(@Valid @RequestBody CriterioEvaluacionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(criterioService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<CriterioEvaluacionDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody CriterioEvaluacionDTO dto
    ) {
        return ResponseEntity.ok(criterioService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        criterioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/globales")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR', 'PRACTICANTE')")
    public ResponseEntity<List<CriterioEvaluacionDTO>> listarGlobales() {
        return ResponseEntity.ok(criterioService.listarGlobales());
    }
}