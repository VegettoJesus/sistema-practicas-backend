package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.AreaDTO;
import com.example.sistema_practicas.service.AreaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/areas")
@RequiredArgsConstructor
public class AreaController {

    private final AreaService areaService;

    @GetMapping
    public ResponseEntity<List<AreaDTO>> listarTodas() {
        return ResponseEntity.ok(areaService.listarTodas());
    }

    @GetMapping("/activas")
    public ResponseEntity<List<AreaDTO>> listarActivas() {
        return ResponseEntity.ok(areaService.listarActivas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AreaDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(areaService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AreaDTO> crear(@Valid @RequestBody AreaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(areaService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AreaDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody AreaDTO dto
    ) {
        return ResponseEntity.ok(areaService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        areaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}