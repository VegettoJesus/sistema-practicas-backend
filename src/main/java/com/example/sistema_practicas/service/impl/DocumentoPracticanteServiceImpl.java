package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.DocumentoPracticanteDTO;
import com.example.sistema_practicas.entity.DocumentoPracticante;
import com.example.sistema_practicas.entity.Practicante;
import com.example.sistema_practicas.entity.TipoDocumento;
import com.example.sistema_practicas.entity.Usuario;
import com.example.sistema_practicas.repository.DocumentoPracticanteRepository;
import com.example.sistema_practicas.repository.PracticanteRepository;
import com.example.sistema_practicas.repository.TipoDocumentoRepository;
import com.example.sistema_practicas.repository.UsuarioRepository;
import com.example.sistema_practicas.service.DocumentoPracticanteService;
import com.example.sistema_practicas.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DocumentoPracticanteServiceImpl implements DocumentoPracticanteService {

    private final DocumentoPracticanteRepository documentoRepository;
    private final PracticanteRepository practicanteRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final FileStorageService fileStorageService;
    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_APROBADO  = "APROBADO";
    public static final String ESTADO_RECHAZADO = "RECHAZADO";

    @Override
    @Transactional(readOnly = true)
    public List<DocumentoPracticanteDTO> listarTodos() {
        return documentoRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentoPracticanteDTO> listarPorPracticante(UUID practicanteId) {
        return documentoRepository.findByPracticanteIdOrderByFechaSubidaDesc(practicanteId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentoPracticanteDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public DocumentoPracticanteDTO crear(DocumentoPracticanteDTO dto, UUID subidoPorId) {
        Practicante practicante = practicanteRepository.findById(dto.getPracticanteId())
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        TipoDocumento tipoDocumento = tipoDocumentoRepository.findById(dto.getTipoDocumentoId())
                .orElseThrow(() -> new IllegalArgumentException("Tipo de documento no encontrado"));

        Usuario subidoPor = usuarioRepository.findById(subidoPorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario que sube el documento no encontrado"));

        if (documentoRepository.existsByPracticanteIdAndTipoDocumentoIdAndActivoTrue(
                dto.getPracticanteId(), dto.getTipoDocumentoId())) {
            throw new IllegalArgumentException("Este practicante ya tiene un documento activo de este tipo");
        }

        DocumentoPracticante documento = new DocumentoPracticante();
        documento.setPracticante(practicante);
        documento.setTipoDocumento(tipoDocumento);
        documento.setNombre(dto.getNombre().trim());
        documento.setArchivoUrl(dto.getArchivoUrl().trim());
        documento.setSubidoPor(subidoPor);
        documento.setActivo(true);

        if (Boolean.TRUE.equals(tipoDocumento.getRequiereAprobacion())) {
            documento.setEstadoAprobacion(ESTADO_PENDIENTE);
        } else {
            documento.setEstadoAprobacion(ESTADO_APROBADO);
        }

        return convertirADTO(documentoRepository.save(documento));
    }

    @Override
    public DocumentoPracticanteDTO actualizar(UUID id, DocumentoPracticanteDTO dto) {
        DocumentoPracticante documento = buscarPorId(id);

        boolean fileReplaced = dto.getArchivoUrl() != null
                && !dto.getArchivoUrl().equals(documento.getArchivoUrl());

        if (fileReplaced) {
            fileStorageService.deleteByUrl(documento.getArchivoUrl());

            if (documento.getTipoDocumento() != null
                    && Boolean.TRUE.equals(documento.getTipoDocumento().getRequiereAprobacion())) {
                documento.setEstadoAprobacion(ESTADO_PENDIENTE);
                documento.setAprobadoPor(null);
                documento.setFechaAprobacion(null);
                documento.setComentarioAprobacion(null);
            }
        }

        documento.setNombre(dto.getNombre().trim());
        documento.setArchivoUrl(dto.getArchivoUrl().trim());

        if (dto.getActivo() != null) {
            documento.setActivo(dto.getActivo());
        }

        return convertirADTO(documentoRepository.save(documento));
    }

    @Override
    public void eliminar(UUID id) {
        DocumentoPracticante documento = buscarPorId(id);
        // Baja lógica
        documento.setActivo(false);
        documentoRepository.save(documento);
    }

    @Override
    public DocumentoPracticanteDTO aprobar(UUID id, UUID aprobadorId) {
        DocumentoPracticante doc = buscarPorId(id);

        if (!ESTADO_PENDIENTE.equals(doc.getEstadoAprobacion())) {
            throw new IllegalArgumentException("Solo se pueden aprobar documentos en estado PENDIENTE");
        }

        Usuario aprobador = usuarioRepository.findById(aprobadorId)
                .orElseThrow(() -> new IllegalArgumentException("Aprobador no encontrado"));

        doc.setEstadoAprobacion(ESTADO_APROBADO);
        doc.setAprobadoPor(aprobador);
        doc.setFechaAprobacion(LocalDateTime.now());
        doc.setComentarioAprobacion(null);

        return convertirADTO(documentoRepository.save(doc));
    }

    @Override
    public DocumentoPracticanteDTO rechazar(UUID id, UUID aprobadorId, String comentario) {
        DocumentoPracticante doc = buscarPorId(id);

        if (!ESTADO_PENDIENTE.equals(doc.getEstadoAprobacion())) {
            throw new IllegalArgumentException("Solo se pueden rechazar documentos en estado PENDIENTE");
        }

        if (comentario == null || comentario.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el motivo del rechazo");
        }

        Usuario aprobador = usuarioRepository.findById(aprobadorId)
                .orElseThrow(() -> new IllegalArgumentException("Aprobador no encontrado"));

        doc.setEstadoAprobacion(ESTADO_RECHAZADO);
        doc.setAprobadoPor(aprobador);
        doc.setFechaAprobacion(LocalDateTime.now());
        doc.setComentarioAprobacion(comentario.trim());

        return convertirADTO(documentoRepository.save(doc));
    }


    private DocumentoPracticante buscarPorId(UUID id) {
        return documentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Documento no encontrado con ID: " + id));
    }

    private DocumentoPracticanteDTO convertirADTO(DocumentoPracticante doc) {
        DocumentoPracticanteDTO dto = new DocumentoPracticanteDTO();
        dto.setId(doc.getId());
        dto.setNombre(doc.getNombre());
        dto.setArchivoUrl(doc.getArchivoUrl());
        dto.setFechaSubida(doc.getFechaSubida());
        dto.setActivo(doc.getActivo());

        dto.setEstadoAprobacion(doc.getEstadoAprobacion());
        dto.setFechaAprobacion(doc.getFechaAprobacion());
        dto.setComentarioAprobacion(doc.getComentarioAprobacion());

        if (doc.getPracticante() != null) {
            dto.setPracticanteId(doc.getPracticante().getId());
            if (doc.getPracticante().getUsuario() != null) {
                dto.setPracticanteNombre(doc.getPracticante().getUsuario().getNombre() + " " +
                        doc.getPracticante().getUsuario().getApellido());
            }
        }

        if (doc.getTipoDocumento() != null) {
            dto.setTipoDocumentoId(doc.getTipoDocumento().getId());
            dto.setTipoDocumentoNombre(doc.getTipoDocumento().getNombre());
            dto.setRequiereAprobacion(doc.getTipoDocumento().getRequiereAprobacion());
        }

        if (doc.getSubidoPor() != null) {
            dto.setSubidoPorNombre(doc.getSubidoPor().getNombre() + " " +
                    doc.getSubidoPor().getApellido());
        }

        if (doc.getAprobadoPor() != null) {
            dto.setAprobadoPorNombre(doc.getAprobadoPor().getNombre() + " " +
                    doc.getAprobadoPor().getApellido());
        }

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentoPracticanteDTO> listarPorUsuarioId(UUID usuarioId) {
        Practicante p = practicanteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró un perfil de practicante para este usuario"));
        return listarPorPracticante(p.getId());
    }
}