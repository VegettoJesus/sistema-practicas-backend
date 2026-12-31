package com.example.sistema_practicas.service;

import com.example.sistema_practicas.dto.CertificadoDTO;

import java.util.List;
import java.util.UUID;

public interface CertificadoService {
    List<CertificadoDTO> listarTodos();

    List<CertificadoDTO> listarMisCertificados(UUID usuarioId);

    CertificadoDTO obtenerPorId(UUID id);

    CertificadoDTO emitir(CertificadoDTO dto, UUID emitidoPorId);

    void anular(UUID id);
}