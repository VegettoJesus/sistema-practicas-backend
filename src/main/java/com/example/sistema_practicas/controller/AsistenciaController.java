package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.AsistenciaDTO;
import com.example.sistema_practicas.dto.AsistenciaPreviewDTO;
import com.example.sistema_practicas.dto.ResumenPracticanteDTO;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.AsistenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/asistencias")
@RequiredArgsConstructor
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<AsistenciaDTO>> listarTodas(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (hasAny(userDetails, "ROLE_ADMIN", "ROLE_RRHH")) {
            return ResponseEntity.ok(asistenciaService.listarTodas());
        }
        if (hasAny(userDetails, "ROLE_SUPERVISOR")) {
            return ResponseEntity.ok(
                    asistenciaService.listarPorSupervisor(userDetails.getId())
            );
        }
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/mis-asistencias")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<List<AsistenciaDTO>> misAsistencias(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(asistenciaService.listarMisAsistencias(userDetails.getId()));
    }

    @GetMapping("/practicante/{practicanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<AsistenciaDTO>> listarPorPracticante(
            @PathVariable UUID practicanteId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (hasAny(userDetails, "ROLE_SUPERVISOR") &&
                !hasAny(userDetails, "ROLE_ADMIN", "ROLE_RRHH")) {
            boolean esSuyo = asistenciaService
                    .listarPorSupervisor(userDetails.getId()).stream()
                    .anyMatch(a -> a.getPracticanteId().equals(practicanteId));
            if (!esSuyo) {
                return ResponseEntity.ok(List.of());
            }
        }
        return ResponseEntity.ok(asistenciaService.listarPorPracticante(practicanteId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<AsistenciaDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(asistenciaService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<AsistenciaDTO> registrar(
            @Valid @RequestBody AsistenciaDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(asistenciaService.registrar(dto, userDetails.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<AsistenciaDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody AsistenciaDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(asistenciaService.actualizar(id, dto, userDetails.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        asistenciaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private boolean hasAny(CustomUserDetails user, String... roles) {
        return user.getAuthorities().stream().anyMatch(a -> {
            for (String r : roles) if (a.getAuthority().equals(r)) return true;
            return false;
        });
    }

    @GetMapping("/hoy")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<AsistenciaDTO> miAsistenciaHoy(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(asistenciaService.obtenerAsistenciaHoy(userDetails.getId()));
    }

    @PostMapping("/marcar")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<AsistenciaDTO> marcarAsistenciaHoy(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(asistenciaService.marcarAsistenciaHoy(userDetails.getId()));
    }

    @GetMapping("/resumen")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<ResumenPracticanteDTO> resumen(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(asistenciaService.obtenerResumen(userDetails.getId()));
    }

    @GetMapping("/preview/practicante/{practicanteId}")
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR')")
    public ResponseEntity<AsistenciaPreviewDTO> preview(
            @PathVariable UUID practicanteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(
                asistenciaService.previewDesdeAsistencias(practicanteId, desde, hasta));
    }
}