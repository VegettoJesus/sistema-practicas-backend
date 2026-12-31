package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.*;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.FileStorageService;
import com.example.sistema_practicas.service.ObjetivoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/objetivos")
@RequiredArgsConstructor
public class ObjetivoController {

    private final ObjetivoService objetivoService;
    private final FileStorageService fileStorage;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR','PRACTICANTE')")
    public ResponseEntity<List<ObjetivoDTO>> listar(
            @AuthenticationPrincipal CustomUserDetails u) {
        return ResponseEntity.ok(objetivoService.listarSegunRol(u));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR','PRACTICANTE')")
    public ResponseEntity<ObjetivoDTO> obtener(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails u) {
        return ResponseEntity.ok(objetivoService.obtener(id, u));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR')")
    public ResponseEntity<ObjetivoDTO> crear(
            @Valid @RequestBody ObjetivoCreateDTO dto,
            @AuthenticationPrincipal CustomUserDetails u) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objetivoService.crear(dto, u));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR')")
    public ResponseEntity<ObjetivoDTO> actualizar(
            @PathVariable UUID id,
            @RequestBody ObjetivoCreateDTO dto,
            @AuthenticationPrincipal CustomUserDetails u) {
        return ResponseEntity.ok(objetivoService.actualizar(id, dto, u));
    }

    @PatchMapping("/{id}/checklist/{itemId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','PRACTICANTE')")
    public ResponseEntity<ObjetivoDTO> toggleChecklist(
            @PathVariable UUID id,
            @PathVariable UUID itemId,
            @RequestParam("completado") boolean completado,
            @AuthenticationPrincipal CustomUserDetails u) {
        return ResponseEntity.ok(objetivoService.toggleChecklist(id, itemId, completado, u));
    }

    @PostMapping("/{id}/comentarios")
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR','PRACTICANTE')")
    public ResponseEntity<ComentarioDTO> comentar(
            @PathVariable UUID id,
            @Valid @RequestBody ComentarioDTO dto,
            @AuthenticationPrincipal CustomUserDetails u) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objetivoService.comentar(id, dto, u));
    }

    @PostMapping(value = "/{id}/archivos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR','PRACTICANTE')")
    public ResponseEntity<ArchivoDTO> subirArchivo(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails u) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objetivoService.subirArchivo(id, file, u));
    }

    @DeleteMapping("/{id}/archivos/{archivoId}")
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR')")
    public ResponseEntity<Void> eliminarArchivo(
            @PathVariable UUID id,
            @PathVariable UUID archivoId,
            @AuthenticationPrincipal CustomUserDetails u) {
        objetivoService.eliminarArchivo(id, archivoId, u);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/archivos/{archivoId}/download")
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR','PRACTICANTE')")
    public ResponseEntity<Resource> descargarArchivo(
            @PathVariable UUID id,
            @PathVariable UUID archivoId,
            @AuthenticationPrincipal CustomUserDetails u) {

        ArchivoDescargaDTO info = objetivoService.prepararDescarga(id, archivoId, u);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + info.getFilename() + "\"")
                .contentType(MediaType.parseMediaType(info.getContentType()))
                .body(info.getResource());
    }

    @PostMapping("/{id}/calificar")
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR')")
    public ResponseEntity<ObjetivoDTO> calificar(
            @PathVariable UUID id,
            @Valid @RequestBody CalificarObjetivoDTO dto,
            @AuthenticationPrincipal CustomUserDetails u) {
        return ResponseEntity.ok(objetivoService.calificar(id, dto, u));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<Void> eliminar(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails u) {
        objetivoService.eliminar(id, u);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preview/practicante/{practicanteId}")
    @PreAuthorize("hasAnyRole('ADMIN','RRHH','SUPERVISOR')")
    public ResponseEntity<ObjetivoPreviewDTO> preview(
            @PathVariable UUID practicanteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) List<UUID> includeIds) {
        return ResponseEntity.ok(
                objetivoService.previewDesdeObjetivos(practicanteId, desde, hasta, includeIds));
    }
}