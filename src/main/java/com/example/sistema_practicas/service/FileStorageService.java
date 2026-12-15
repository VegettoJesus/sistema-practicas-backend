package com.example.sistema_practicas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    @Value("${app.upload.documentos-dir:uploads/documentos}")
    private String documentosDir;

    @Value("${app.upload.justificaciones-dir:uploads/justificaciones}")
    private String justificacionesDir;

    /** Guarda un PDF en uploads/documentos/ (usado por DocumentoPracticante) */
    public String storePdf(MultipartFile file) {
        return storePdfInDir(file, documentosDir, "documentos");
    }

    /** Guarda un PDF en uploads/justificaciones/ (usado por Justificacion) */
    public String storeJustificationPdf(MultipartFile file) {
        return storePdfInDir(file, justificacionesDir, "justificaciones");
    }

    /**
     * Método genérico interno.
     * @param file     archivo a guardar
     * @param uploadDir carpeta base (ej. uploads/documentos)
     * @param category subcarpeta para la URL (ej. "documentos")
     * @return URL relativa: /uploads/documentos/<uuid>.pdf
     */
    private String storePdfInDir(MultipartFile file, String uploadDir, String category) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo es obligatorio");
        }

        String contentType = file.getContentType();
        String originalName = file.getOriginalFilename();

        if (contentType == null || !contentType.equalsIgnoreCase("application/pdf")) {
            throw new IllegalArgumentException("Solo se permiten archivos PDF");
        }
        if (originalName == null || !originalName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("El archivo debe tener extensión .pdf");
        }

        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);

            String storedName = UUID.randomUUID() + ".pdf";
            Path target = dir.resolve(storedName).normalize();

            if (!target.startsWith(dir)) {
                throw new IllegalArgumentException("Ruta de archivo inválida");
            }

            file.transferTo(target.toFile());

            return "/uploads/" + category + "/" + storedName;

        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo PDF", e);
        }
    }

    /**
     * Carga un PDF desde CUALQUIER subcarpeta de uploads/.
     * Ej: /uploads/documentos/abc.pdf
     *     /uploads/justificaciones/xyz.pdf
     */
    public Resource loadAsResource(String publicUrl) {
        if (publicUrl == null || !publicUrl.startsWith("/uploads/")) {
            throw new IllegalArgumentException("URL de archivo inválida: " + publicUrl);
        }

        String relativePath = publicUrl.substring("/uploads/".length());
        Path base = Paths.get("uploads").toAbsolutePath().normalize();
        Path target = base.resolve(relativePath).normalize();

        if (!target.startsWith(base)) {
            throw new IllegalArgumentException("Ruta de archivo inválida");
        }

        if (!Files.exists(target)) {
            throw new IllegalArgumentException("El archivo no existe en el servidor: " + publicUrl);
        }

        return new FileSystemResource(target);
    }

    /**
     * Elimina un archivo desde CUALQUIER subcarpeta de uploads/.
     * Si la URL no es válida, no hace nada (silencioso).
     */
    public void deleteByUrl(String publicUrl) {
        if (publicUrl == null || !publicUrl.startsWith("/uploads/")) return;

        String relativePath = publicUrl.substring("/uploads/".length());
        try {
            Path base = Paths.get("uploads").toAbsolutePath().normalize();
            Path target = base.resolve(relativePath).normalize();

            if (target.startsWith(base)) {
                boolean deleted = Files.deleteIfExists(target);
                if (deleted) {
                    log.info("🗑️ Archivo eliminado: {}", target);
                }
            }
        } catch (IOException e) {
            log.warn("No se pudo eliminar el archivo: {}", publicUrl, e);
        }
    }
}