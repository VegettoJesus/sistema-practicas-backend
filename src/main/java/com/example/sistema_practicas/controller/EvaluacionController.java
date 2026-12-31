package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.EvaluacionDTO;
import com.example.sistema_practicas.entity.Practicante;
import com.example.sistema_practicas.repository.PracticanteRepository;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.EvaluacionService;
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
@RequestMapping("/api/evaluaciones")
@RequiredArgsConstructor
public class EvaluacionController {

    private final EvaluacionService evaluacionService;
    private final PracticanteRepository practicanteRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<EvaluacionDTO>> listarTodas(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (hasAny(userDetails, "ROLE_ADMIN", "ROLE_RRHH")) {
            return ResponseEntity.ok(evaluacionService.listarTodas());
        }
        if (hasAny(userDetails, "ROLE_SUPERVISOR")) {
            return ResponseEntity.ok(
                    evaluacionService.listarPorSupervisor(userDetails.getId())
            );
        }
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/practicante/{practicanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<List<EvaluacionDTO>> listarPorPracticante(
            @PathVariable UUID practicanteId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (hasAny(userDetails, "ROLE_SUPERVISOR")
                && !hasAny(userDetails, "ROLE_ADMIN", "ROLE_RRHH")) {
            boolean esSuyo = evaluacionService.listarPorSupervisor(userDetails.getId())
                    .stream()
                    .anyMatch(e -> e.getPracticanteId().equals(practicanteId));
            if (!esSuyo) {
                return ResponseEntity.ok(List.of());
            }
        }
        return ResponseEntity.ok(evaluacionService.listarPorPracticante(practicanteId));
    }

    @GetMapping("/periodo/{periodoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<EvaluacionDTO>> listarPorPeriodo(@PathVariable UUID periodoId) {
        return ResponseEntity.ok(evaluacionService.listarPorPeriodo(periodoId));
    }

    @GetMapping("/mis-evaluaciones")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<List<EvaluacionDTO>> misEvaluaciones(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(evaluacionService.listarMisEvaluaciones(userDetails.getId()));
    }

    @GetMapping("/mis-evaluaciones-como-evaluador")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<EvaluacionDTO>> misEvaluacionesComoEvaluador(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(evaluacionService.listarPorEvaluador(userDetails.getId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<EvaluacionDTO> obtener(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        EvaluacionDTO dto = evaluacionService.obtenerPorId(id);
        verificarAcceso(userDetails, dto);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<EvaluacionDTO> crear(
            @Valid @RequestBody EvaluacionDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(evaluacionService.crear(dto, userDetails.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<EvaluacionDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody EvaluacionDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        EvaluacionDTO existente = evaluacionService.obtenerPorId(id);
        verificarAcceso(userDetails, existente);
        return ResponseEntity.ok(evaluacionService.actualizar(id, dto));
    }

    @PostMapping("/{id}/finalizar")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<EvaluacionDTO> finalizar(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        EvaluacionDTO existente = evaluacionService.obtenerPorId(id);
        verificarAcceso(userDetails, existente);
        return ResponseEntity.ok(evaluacionService.finalizar(id));
    }

    @PostMapping("/{id}/anular")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<EvaluacionDTO> anular(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        EvaluacionDTO existente = evaluacionService.obtenerPorId(id);
        verificarAcceso(userDetails, existente);
        return ResponseEntity.ok(evaluacionService.anular(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<Void> eliminar(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        EvaluacionDTO existente = evaluacionService.obtenerPorId(id);
        verificarAcceso(userDetails, existente);
        evaluacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private boolean hasAny(CustomUserDetails user, String... roles) {
        return user.getAuthorities().stream().anyMatch(a -> {
            for (String r : roles) if (a.getAuthority().equals(r)) return true;
            return false;
        });
    }

    private void verificarAcceso(CustomUserDetails userDetails, EvaluacionDTO dto) {
        if (hasAny(userDetails, "ROLE_ADMIN", "ROLE_RRHH")) return;

        if (hasAny(userDetails, "ROLE_SUPERVISOR")) {
            boolean esSuyo = evaluacionService.listarPorSupervisor(userDetails.getId())
                    .stream().anyMatch(e -> e.getId().equals(dto.getId()));
            if (esSuyo) return;
        }

        if (hasAny(userDetails, "ROLE_PRACTICANTE")) {
            Practicante p = practicanteRepository.findByUsuarioId(userDetails.getId())
                    .orElse(null);
            if (p != null && p.getId().equals(dto.getPracticanteId())) return;
        }

        throw new AccessDeniedException("No tiene acceso a esta evaluación");
    }
}