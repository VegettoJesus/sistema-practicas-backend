package com.example.sistema_practicas.repository;

import com.example.sistema_practicas.entity.Certificado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CertificadoRepository extends JpaRepository<Certificado, UUID> {

    List<Certificado> findByPracticanteIdAndActivoTrueOrderByFechaEmisionDesc(UUID practicanteId);

    boolean existsByPracticanteIdAndActivoTrue(UUID practicanteId);
}