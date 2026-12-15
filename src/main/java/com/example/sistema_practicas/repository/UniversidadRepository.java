package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Universidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UniversidadRepository extends JpaRepository<Universidad, UUID> {

    boolean existsByNombreIgnoreCase(String nombre);
}