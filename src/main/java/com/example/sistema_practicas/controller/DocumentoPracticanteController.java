package com.example.sistema_practicas.controller;

import com.example.sistema_practicas.dto.DocumentoPracticanteDTO;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.DocumentoPracticanteService;
import com.example.sistema_practicas.service.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documentos-practicante")
@RequiredArgsConstructor
public class DocumentoPracticanteController {

    private final DocumentoPracticanteService documentoService;
    private final FileStorageService fileStorageService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<List<DocumentoPracticanteDTO>> listarTodos() {
        return ResponseEntity.ok(documentoService.listarTodos());
    }

    @GetMapping("/practicante/{practicanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<List<DocumentoPracticanteDTO>> listarPorPracticante(@PathVariable UUID practicanteId) {
        return ResponseEntity.ok(documentoService.listarPorPracticante(practicanteId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE')")
    public ResponseEntity<DocumentoPracticanteDTO> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(documentoService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE')")
    public ResponseEntity<DocumentoPracticanteDTO> crear(
            @Valid @RequestBody DocumentoPracticanteDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentoService.crear(dto, userDetails.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE')")
    public ResponseEntity<DocumentoPracticanteDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody DocumentoPracticanteDTO dto
    ) {
        return ResponseEntity.ok(documentoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        documentoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE')")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        DocumentoPracticanteDTO doc = documentoService.obtenerPorId(id);

        if (doc.getArchivoUrl() == null) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = fileStorageService.loadAsResource(doc.getArchivoUrl());

        String filename = doc.getNombre() != null ? doc.getNombre() : "documento.pdf";
        String safeName = filename.replace("\"", "").replaceAll("[\\r\\n]", "");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + safeName + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE')")
    public ResponseEntity<DocumentoPracticanteDTO> upload(
            @RequestParam("practicanteId") UUID practicanteId,
            @RequestParam("tipoDocumentoId") UUID tipoDocumentoId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String url = fileStorageService.storePdf(file);

        DocumentoPracticanteDTO dto = new DocumentoPracticanteDTO();
        dto.setPracticanteId(practicanteId);
        dto.setTipoDocumentoId(tipoDocumentoId);
        dto.setNombre(file.getOriginalFilename());
        dto.setArchivoUrl(url);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentoService.crear(dto, userDetails.getId()));
    }

    @PutMapping(value = "/{id}/replace-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH', 'PRACTICANTE')")
    public ResponseEntity<DocumentoPracticanteDTO> replaceFile(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "activo", required = false) Boolean activo
    ) {
        String url = fileStorageService.storePdf(file);

        DocumentoPracticanteDTO dto = new DocumentoPracticanteDTO();
        dto.setNombre(file.getOriginalFilename());
        dto.setArchivoUrl(url);
        dto.setActivo(activo != null ? activo : true);

        return ResponseEntity.ok(documentoService.actualizar(id, dto));
    }

    @PostMapping("/{id}/aprobar")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<DocumentoPracticanteDTO> aprobar(
            @PathVariable UUID id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(documentoService.aprobar(id, userDetails.getId()));
    }

    @PostMapping("/{id}/rechazar")
    @PreAuthorize("hasAnyRole('ADMIN', 'RRHH')")
    public ResponseEntity<DocumentoPracticanteDTO> rechazar(
            @PathVariable UUID id,
            @RequestParam("comentario") String comentario,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(documentoService.rechazar(id, userDetails.getId(), comentario));
    }

    @GetMapping("/mis-documentos")
    @PreAuthorize("hasRole('PRACTICANTE')")
    public ResponseEntity<List<DocumentoPracticanteDTO>> misDocumentos(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(documentoService.listarPorUsuarioId(userDetails.getId()));
    }
}