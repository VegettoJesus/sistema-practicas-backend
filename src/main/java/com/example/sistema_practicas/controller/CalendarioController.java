package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.CalendarioDTO;
import com.example.sistema_practicas.service.CalendarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/calendario")
@RequiredArgsConstructor
public class CalendarioController {

    private final CalendarioService calendarioService;

    @GetMapping
    public ResponseEntity<List<CalendarioDTO>> listarTodos() {
        return ResponseEntity.ok(calendarioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CalendarioDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(calendarioService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CalendarioDTO> crear(@Valid @RequestBody CalendarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(calendarioService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CalendarioDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody CalendarioDTO dto
    ) {
        return ResponseEntity.ok(calendarioService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        calendarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}