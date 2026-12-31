package com.example.sistema_practicas.dto;

import lombok.Data;
import org.springframework.core.io.Resource;

@Data
public class ArchivoDescargaDTO {
    private Resource resource;
    private String filename;
    private String contentType; // "application/pdf", "image/png", "image/jpeg"
}