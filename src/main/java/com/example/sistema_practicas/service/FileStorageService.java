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
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    @Value("${app.upload.documentos-dir:uploads/documentos}")
    private String documentosDir;

    @Value("${app.upload.justificaciones-dir:uploads/justificaciones}")
    private String justificacionesDir;

    @Value("${app.upload.objetivos-dir:uploads/objetivos}")
    private String objetivosDir;
    private static final Set<String> EXTS_PDF      = Set.of("pdf");
    private static final Set<String> MIMES_PDF     = Set.of("application/pdf");

    private static final Set<String> EXTS_OBJETIVO = Set.of("jpg", "jpeg", "png", "pdf");
    private static final Set<String> MIMES_OBJETIVO = Set.of(
            "image/jpeg", "image/png", "application/pdf"
    );

    /** PDF para DocumentoPracticante */
    public String storePdf(MultipartFile file) {
        return storeFileInDir(file, documentosDir, "documentos", EXTS_PDF, MIMES_PDF);
    }

    /** PDF para Justificacion */
    public String storeJustificationPdf(MultipartFile file) {
        return storeFileInDir(file, justificacionesDir, "justificaciones", EXTS_PDF, MIMES_PDF);
    }

    /** Imagen/PDF para Objetivo (JPG, PNG o PDF) */
    public String storeObjetivoFile(MultipartFile file) {
        return storeFileInDir(file, objetivosDir, "objetivos", EXTS_OBJETIVO, MIMES_OBJETIVO);
    }

    private String storeFileInDir(
            MultipartFile file,
            String uploadDir,
            String category,
            Set<String> allowedExts,
            Set<String> allowedMimes
    ) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo es obligatorio");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            throw new IllegalArgumentException("Nombre de archivo inválido");
        }

        String ext = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase();
        if (!allowedExts.contains(ext)) {
            throw new IllegalArgumentException(
                    "Extensión no permitida: ." + ext + ". Permitidas: " + allowedExts);
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedMimes.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Tipo MIME no permitido: " + contentType);
        }

        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);

            String storedName = UUID.randomUUID() + "." + ext;
            Path target = dir.resolve(storedName).normalize();

            if (!target.startsWith(dir)) {
                throw new IllegalArgumentException("Ruta de archivo inválida");
            }

            file.transferTo(target.toFile());

            return "/uploads/" + category + "/" + storedName;

        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo", e);
        }
    }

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

    public void deleteByUrl(String publicUrl) {
        if (publicUrl == null || !publicUrl.startsWith("/uploads/")) return;
        String relativePath = publicUrl.substring("/uploads/".length());
        try {
            Path base = Paths.get("uploads").toAbsolutePath().normalize();
            Path target = base.resolve(relativePath).normalize();
            if (target.startsWith(base)) {
                boolean deleted = Files.deleteIfExists(target);
                if (deleted) log.info("🗑️ Archivo eliminado: {}", target);
            }
        } catch (IOException e) {
            log.warn("No se pudo eliminar el archivo: {}", publicUrl, e);
        }
    }
}