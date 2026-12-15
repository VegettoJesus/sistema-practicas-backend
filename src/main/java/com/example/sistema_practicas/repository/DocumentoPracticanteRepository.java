package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.DocumentoPracticante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentoPracticanteRepository extends JpaRepository<DocumentoPracticante, UUID> {

    // Para listar los documentos de un practicante específico
    List<DocumentoPracticante> findByPracticanteIdOrderByFechaSubidaDesc(UUID practicanteId);

    // Para validar que no suba dos veces el mismo tipo de documento (si está activo)
    boolean existsByPracticanteIdAndTipoDocumentoIdAndActivoTrue(UUID practicanteId, UUID tipoDocumentoId);
}