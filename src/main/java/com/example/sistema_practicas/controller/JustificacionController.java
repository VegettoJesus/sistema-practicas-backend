package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.JustificacionDTO;
import com.example.sistema_practicas.dto.RechazoJustificacionDTO;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.JustificacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.example.sistema_practicas.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/justificaciones")
@RequiredArgsConstructor
public class JustificacionController {

    private final JustificacionService justificacionService;
    private final FileStorageService fileStorageService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<JustificacionDTO>> listarTodas() {
        return ResponseEntity.ok(justificacionService.listarTodas());
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<JustificacionDTO>> listarPendientes() {
        return ResponseEntity.ok(justificacionService.listarPendientes());
    }

    @GetMapping("/asistencia/{asistenciaId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<List<JustificacionDTO>> listarPorAsistencia(
            @PathVariable UUID asistenciaId) {
        return ResponseEntity.ok(justificacionService.listarPorAsistencia(asistenciaId));
    }

    @GetMapping("/practicante/{practicanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'SUPERVISOR')")
    public ResponseEntity<List<JustificacionDTO>> listarPorPracticante(
            @PathVariable UUID practicanteId) {
        return ResponseEntity.ok(justificacionService.listarPorPracticante(practicanteId));
    }

    @GetMapping("/mis-justificaciones")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<List<JustificacionDTO>> misJustificaciones(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(justificacionService.listarMisJustificaciones(userDetails.getId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE', 'SUPERVISOR')")
    public ResponseEntity<JustificacionDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(justificacionService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE')")
    public ResponseEntity<JustificacionDTO> crear(
            @Valid @RequestBody JustificacionDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(justificacionService.crear(dto, userDetails.getId()));
    }

    @PostMapping("/{id}/aprobar")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<JustificacionDTO> aprobar(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(justificacionService.aprobar(id, userDetails.getId()));
    }

    @PostMapping("/{id}/rechazar")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<JustificacionDTO> rechazar(
            @PathVariable UUID id,
            @Valid @RequestBody RechazoJustificacionDTO body,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                justificacionService.rechazar(id, body.getMotivo(), userDetails.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE')")
    public ResponseEntity<Void> eliminar(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        justificacionService.eliminar(id, userDetails.getId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE')")
    public ResponseEntity<JustificacionDTO> upload(
            @RequestParam("asistenciaId") UUID asistenciaId,
            @RequestParam("tipo") String tipo,
            @RequestParam("descripcion") String descripcion,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        JustificacionDTO dto = new JustificacionDTO();
        dto.setAsistenciaId(asistenciaId);
        dto.setTipo(tipo);
        dto.setDescripcion(descripcion);

        if (file != null && !file.isEmpty()) {
            String url = fileStorageService.storeJustificationPdf(file);
            dto.setArchivoUrl(url);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(justificacionService.crear(dto, userDetails.getId()));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE')")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        JustificacionDTO j = justificacionService.obtenerPorId(id);

        if (j.getArchivoUrl() == null) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = fileStorageService.loadAsResource(j.getArchivoUrl());

        String filename = j.getArchivoUrl().substring(j.getArchivoUrl().lastIndexOf("/") + 1);
        String safeName = filename.replace("\"", "").replaceAll("[\\r\\n]", "");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + safeName + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }
}