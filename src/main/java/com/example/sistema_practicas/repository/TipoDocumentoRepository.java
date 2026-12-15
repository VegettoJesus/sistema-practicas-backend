package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TipoDocumentoRepository extends JpaRepository<TipoDocumento, UUID> {

    boolean existsByNombreIgnoreCase(String nombre);
}