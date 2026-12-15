package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.CertificadoDTO;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.CertificadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/certificados")
@RequiredArgsConstructor
public class CertificadoController {

    private final CertificadoService certificadoService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<CertificadoDTO>> listarTodos() {
        return ResponseEntity.ok(certificadoService.listarTodos());
    }

    @GetMapping("/mis-certificados")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<List<CertificadoDTO>> misCertificados(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(certificadoService.listarMisCertificados(userDetails.getId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<CertificadoDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(certificadoService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<CertificadoDTO> emitir(
            @Valid @RequestBody CertificadoDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(certificadoService.emitir(dto, userDetails.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> anular(@PathVariable UUID id) {
        certificadoService.anular(id);
        return ResponseEntity.noContent().build();
    }
}