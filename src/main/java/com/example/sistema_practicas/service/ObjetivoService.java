package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.*;
import com.example.sistema_practicas.security.CustomUserDetails;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ObjetivoService {

    List<ObjetivoDTO> listarSegunRol(CustomUserDetails u);

    ObjetivoDTO obtener(UUID id, CustomUserDetails u);

    ObjetivoDTO crear(ObjetivoCreateDTO dto, CustomUserDetails u);

    ObjetivoDTO actualizar(UUID id, ObjetivoCreateDTO dto, CustomUserDetails u);

    ObjetivoDTO toggleChecklist(UUID objetivoId, UUID itemId, boolean completado, CustomUserDetails u);

    ComentarioDTO comentar(UUID objetivoId, ComentarioDTO dto, CustomUserDetails u);

    ArchivoDTO subirArchivo(UUID objetivoId, MultipartFile file, CustomUserDetails u);

    ArchivoDTO reemplazarArchivo(UUID objetivoId, UUID archivoId, MultipartFile file, CustomUserDetails u);

    void eliminarArchivo(UUID objetivoId, UUID archivoId, CustomUserDetails u);

    ObjetivoDTO calificar(UUID id, CalificarObjetivoDTO dto, CustomUserDetails u);

    void eliminar(UUID id, CustomUserDetails u);

    ArchivoDescargaDTO prepararDescarga(UUID objetivoId, UUID archivoId, CustomUserDetails u);

    ObjetivoPreviewDTO previewDesdeObjetivos(UUID practicanteId, LocalDate desde, LocalDate hasta, List<UUID> includeIds);
}