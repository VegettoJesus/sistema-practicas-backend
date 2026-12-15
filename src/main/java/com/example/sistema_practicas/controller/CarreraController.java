package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.CarreraDTO;
import com.example.sistema_practicas.service.CarreraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/carreras")
@RequiredArgsConstructor
public class CarreraController {

    private final CarreraService carreraService;

    @GetMapping
    public ResponseEntity<List<CarreraDTO>> listarTodas() {
        return ResponseEntity.ok(carreraService.listarTodas());
    }

    @GetMapping("/activas")
    public ResponseEntity<List<CarreraDTO>> listarActivas() {
        return ResponseEntity.ok(carreraService.listarActivas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarreraDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(carreraService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CarreraDTO> crear(@Valid @RequestBody CarreraDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(carreraService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CarreraDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody CarreraDTO dto
    ) {
        return ResponseEntity.ok(carreraService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        carreraService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}