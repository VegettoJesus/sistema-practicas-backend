package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.TipoDocumentoDTO;
import com.example.sistema_practicas.service.TipoDocumentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tipos-documentos")
@RequiredArgsConstructor
public class TipoDocumentoController {

    private final TipoDocumentoService tipoDocumentoService;

    @GetMapping
    public ResponseEntity<List<TipoDocumentoDTO>> listarTodos() {
        return ResponseEntity.ok(tipoDocumentoService.listarTodos());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<TipoDocumentoDTO>> listarActivos() {
        return ResponseEntity.ok(tipoDocumentoService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoDocumentoDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(tipoDocumentoService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TipoDocumentoDTO> crear(@Valid @RequestBody TipoDocumentoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tipoDocumentoService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TipoDocumentoDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody TipoDocumentoDTO dto
    ) {
        return ResponseEntity.ok(tipoDocumentoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        tipoDocumentoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}