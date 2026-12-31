package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.DocumentoPracticanteDTO;

import java.util.List;
import java.util.UUID;

public interface DocumentoPracticanteService {

    List<DocumentoPracticanteDTO> listarTodos();

    List<DocumentoPracticanteDTO> listarPorPracticante(UUID practicanteId);

    DocumentoPracticanteDTO obtenerPorId(UUID id);

    DocumentoPracticanteDTO crear(DocumentoPracticanteDTO dto, UUID subidoPorId);

    DocumentoPracticanteDTO actualizar(UUID id, DocumentoPracticanteDTO dto);

    void eliminar(UUID id);

    DocumentoPracticanteDTO aprobar(UUID id, UUID aprobadorId);

    DocumentoPracticanteDTO rechazar(UUID id, UUID aprobadorId, String comentario);

    List<DocumentoPracticanteDTO> listarPorUsuarioId(UUID usuarioId);
}