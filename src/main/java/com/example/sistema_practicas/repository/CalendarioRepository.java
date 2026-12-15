package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Calendario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CalendarioRepository extends JpaRepository<Calendario, UUID> {

    boolean existsByFecha(LocalDate fecha);

    Optional<Calendario> findByFecha(LocalDate fecha);
}