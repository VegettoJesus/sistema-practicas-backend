package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.UniversidadDTO;
import com.example.sistema_practicas.service.UniversidadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/universidades")
@RequiredArgsConstructor
public class UniversidadController {

    private final UniversidadService universidadService;

    @GetMapping
    public ResponseEntity<List<UniversidadDTO>> listarTodas() {
        return ResponseEntity.ok(universidadService.listarTodas());
    }

    @GetMapping("/activas")
    public ResponseEntity<List<UniversidadDTO>> listarActivas() {
        return ResponseEntity.ok(universidadService.listarActivas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UniversidadDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(universidadService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UniversidadDTO> crear(@Valid @RequestBody UniversidadDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(universidadService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UniversidadDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody UniversidadDTO dto
    ) {
        return ResponseEntity.ok(universidadService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        universidadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}