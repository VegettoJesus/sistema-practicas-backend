package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.AsistenciaHistorialDTO;
import com.example.sistema_practicas.service.AsistenciaHistorialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/asistencias")
@RequiredArgsConstructor
public class AsistenciaHistorialController {

    private final AsistenciaHistorialService historialService;

    // Endpoint: GET /api/asistencias/{id}/historial
    @GetMapping("/{asistenciaId}/historial")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<AsistenciaHistorialDTO>> listarHistorial(@PathVariable UUID asistenciaId) {
        return ResponseEntity.ok(historialService.listarPorAsistencia(asistenciaId));
    }
}