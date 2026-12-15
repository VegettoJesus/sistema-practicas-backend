package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.PracticanteDTO;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.PracticanteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/practicantes")
@RequiredArgsConstructor
public class PracticanteController {

    private final PracticanteService practicanteService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<PracticanteDTO>> listarTodos(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (hasAny(userDetails, "ROLE_ADMIN", "ROLE_RRHH")) {
            return ResponseEntity.ok(practicanteService.listarTodos());
        }
        if (hasAny(userDetails, "ROLE_SUPERVISOR")) {
            return ResponseEntity.ok(
                    practicanteService.listarPorSupervisor(userDetails.getId())
            );
        }

        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/usuario-ids")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<UUID>> listarUsuarioIdsRegistrados() {
        return ResponseEntity.ok(practicanteService.listarTodosUsuarioIds());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<PracticanteDTO> obtener(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        PracticanteDTO dto = practicanteService.obtenerPorId(id);
        verificarAcceso(userDetails, dto);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<PracticanteDTO> miPerfil(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(
                practicanteService.obtenerPorUsuarioId(userDetails.getId())
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<PracticanteDTO> crear(
            @Valid @RequestBody PracticanteDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        boolean esAdminORrhh = hasAny(userDetails, "ROLE_ADMIN", "ROLE_RRHH");
        if (!esAdminORrhh) {
            dto.setSupervisorId(userDetails.getId());
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(practicanteService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<PracticanteDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody PracticanteDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        PracticanteDTO existente = practicanteService.obtenerPorId(id);
        verificarAcceso(userDetails, existente);
        return ResponseEntity.ok(practicanteService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        practicanteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private boolean hasAny(CustomUserDetails user, String... roles) {
        return user.getAuthorities().stream()
                .anyMatch(a -> {
                    for (String r : roles) if (a.getAuthority().equals(r)) return true;
                    return false;
                });
    }

    private void verificarAcceso(CustomUserDetails userDetails, PracticanteDTO dto) {
        if (hasAny(userDetails, "ROLE_ADMIN", "ROLE_RRHH")) return;

        if (hasAny(userDetails, "ROLE_SUPERVISOR")
                && userDetails.getId().equals(dto.getSupervisorId())) {
            return;
        }

        throw new AccessDeniedException("No tiene acceso a este practicante");
    }
}