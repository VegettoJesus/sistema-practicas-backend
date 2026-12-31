package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Practicante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PracticanteRepository extends JpaRepository<Practicante, UUID> {

    Optional<Practicante> findByUsuarioId(UUID usuarioId);

    boolean existsByUsuarioId(UUID usuarioId);

    boolean existsByCodigoAlumno(String codigoAlumno);

    List<Practicante> findBySupervisorId(UUID supervisorId);

    Optional<Practicante> findByCodigoAlumnoIgnoreCase(String codigoAlumno);

    Optional<Practicante> findByUsuario_Id(UUID usuarioId);

}