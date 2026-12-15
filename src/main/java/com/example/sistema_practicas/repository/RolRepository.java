package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RolRepository extends JpaRepository<Rol, UUID> {

    Optional<Rol> findByNombreIgnoreCase(String nombre);

    List<Rol> findByNombreIn(Collection<String> nombres);

    boolean existsByNombreIgnoreCase(String nombre);

    /** Todos los roles excepto PRACTICANTE, útil para selects del portal staff. */
    @Query("SELECT r FROM Rol r WHERE UPPER(r.nombre) <> 'PRACTICANTE' ORDER BY r.nombre")
    List<Rol> findRolesStaff();

    /** Cuenta cuántos usuarios tienen asignado este rol (para validar eliminación). */
    @Query(value = "SELECT COUNT(*) FROM usuarios_roles WHERE rol_id = :rolId", nativeQuery = true)
    long countUsuariosConRol(@Param("rolId") UUID rolId);
}