package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.NotificacionDTO;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;

    // Cualquier usuario logueado puede ver sus propias notificaciones
    @GetMapping("/mis-notificaciones")
    public ResponseEntity<List<NotificacionDTO>> misNotificaciones(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(notificacionService.listarMisNotificaciones(userDetails.getId()));
    }

    @GetMapping("/no-leidas/count")
    public ResponseEntity<Long> contarNoLeidas(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(notificacionService.contarNoLeidas(userDetails.getId()));
    }

    @PutMapping("/{id}/leer")
    public ResponseEntity<Void> marcarComoLeida(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        notificacionService.marcarComoLeida(id, userDetails.getId());
        return ResponseEntity.noContent().build();
    }
}