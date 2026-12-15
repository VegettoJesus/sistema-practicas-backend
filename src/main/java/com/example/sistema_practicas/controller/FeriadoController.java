package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.FeriadoDTO;
import com.example.sistema_practicas.service.FeriadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/feriados")
@RequiredArgsConstructor
public class FeriadoController {

    private final FeriadoService feriadoService;

    @GetMapping
    public ResponseEntity<List<FeriadoDTO>> listarTodos() {
        return ResponseEntity.ok(feriadoService.listarTodos());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<FeriadoDTO>> listarActivos() {
        return ResponseEntity.ok(feriadoService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeriadoDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(feriadoService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeriadoDTO> crear(@Valid @RequestBody FeriadoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feriadoService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeriadoDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody FeriadoDTO dto
    ) {
        return ResponseEntity.ok(feriadoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        feriadoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}