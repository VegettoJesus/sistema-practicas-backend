package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Feriado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface FeriadoRepository extends JpaRepository<Feriado, UUID> {

    boolean existsByNombreIgnoreCase(String nombre);
}