package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Carrera;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CarreraRepository extends JpaRepository<Carrera, UUID> {

    boolean existsByNombreIgnoreCase(String nombre);
}