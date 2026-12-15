package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.InstitutoDTO;
import com.example.sistema_practicas.service.InstitutoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/institutos")
@RequiredArgsConstructor
public class InstitutoController {

    private final InstitutoService institutoService;

    @GetMapping
    public ResponseEntity<List<InstitutoDTO>> listarTodos() {
        return ResponseEntity.ok(institutoService.listarTodos());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<InstitutoDTO>> listarActivos() {
        return ResponseEntity.ok(institutoService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InstitutoDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(institutoService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InstitutoDTO> crear(@Valid @RequestBody InstitutoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(institutoService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InstitutoDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody InstitutoDTO dto
    ) {
        return ResponseEntity.ok(institutoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        institutoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}