package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.RolDTO;
import com.example.sistema_practicas.service.RolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RolController {

    private final RolService rolService;

    /**
     * Cualquier usuario autenticado puede listar roles.
     */
    @GetMapping
    public ResponseEntity<List<RolDTO>> listar() {
        return ResponseEntity.ok(rolService.listarTodos());
    }

    /**
     * Solo los roles que pertenecen al portal staff (todos excepto PRACTICANTE).
     */
    @GetMapping("/staff")
    public ResponseEntity<List<RolDTO>> listarStaff() {
        return ResponseEntity.ok(rolService.listarRolesStaff());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RolDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(rolService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RolDTO> crear(@Valid @RequestBody RolDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rolService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RolDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody RolDTO dto
    ) {
        return ResponseEntity.ok(rolService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        rolService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}