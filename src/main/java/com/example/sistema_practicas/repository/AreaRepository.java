package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Area;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AreaRepository extends JpaRepository<Area, UUID> {

    boolean existsByNombreIgnoreCase(String nombre);
}