package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.CertificadoDTO;
import com.example.sistema_practicas.entity.*;
import com.example.sistema_practicas.repository.*;
import com.example.sistema_practicas.service.CertificadoService;
import com.example.sistema_practicas.service.NotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CertificadoServiceImpl implements CertificadoService {

    private final CertificadoRepository certificadoRepository;
    private final PracticanteRepository practicanteRepository;
    private final AreaRepository areaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final NotaRepository notaRepository;
    private final NotaService notaService;

    @Override
    @Transactional(readOnly = true)
    public List<CertificadoDTO> listarTodos() {
        return certificadoRepository.findAll().stream()
                .filter(Certificado::getActivo)
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificadoDTO> listarMisCertificados(UUID usuarioId) {
        Practicante practicante = practicanteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));
        return certificadoRepository.findByPracticanteIdAndActivoTrueOrderByFechaEmisionDesc(practicante.getId()).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CertificadoDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public CertificadoDTO emitir(CertificadoDTO dto, UUID emitidoPorId) {
        if (certificadoRepository.existsByPracticanteIdAndActivoTrue(dto.getPracticanteId())) {
            throw new IllegalArgumentException("Este practicante ya tiene un certificado activo emitido");
        }

        Practicante practicante = practicanteRepository.findById(dto.getPracticanteId())
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        Area area = areaRepository.findById(dto.getAreaId())
                .orElseThrow(() -> new IllegalArgumentException("Área no encontrada"));

        Usuario jefe = usuarioRepository.findById(dto.getJefeId())
                .orElseThrow(() -> new IllegalArgumentException("Jefe no encontrado"));

        Usuario emisor = usuarioRepository.findById(emitidoPorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario emisor no encontrado"));

        Certificado certificado = new Certificado();
        certificado.setPracticante(practicante);
        certificado.setArea(area);
        certificado.setJefe(jefe);
        certificado.setEmitidoPor(emisor);
        certificado.setFechaEmision(LocalDate.now());
        certificado.setActivo(true);

        BigDecimal promedioFinal = notaService.calcularPromedioGeneralPracticante(practicante.getId());

        if (promedioFinal.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException(
                    "No se puede emitir un certificado: el practicante no tiene evaluaciones completadas");
        }
        certificado.setPromedioFinal(promedioFinal);

        int horasTotales = asistenciaRepository
                .findByPracticanteIdAndActivoTrueOrderByFechaDesc(practicante.getId())
                .stream()
                .mapToInt(a -> a.getMinutosTrabajados() != null ? a.getMinutosTrabajados() : 0)
                .sum() / 60;

        if (horasTotales == 0) {
            throw new IllegalArgumentException(
                    "No se puede emitir un certificado: el practicante no tiene horas registradas");
        }
        certificado.setHorasTotales(horasTotales);

        return convertirADTO(certificadoRepository.save(certificado));
    }

    @Override
    public void anular(UUID id) {
        Certificado certificado = buscarPorId(id);
        certificado.setActivo(false);
        certificadoRepository.save(certificado);
    }

    private Certificado buscarPorId(UUID id) {
        return certificadoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Certificado no encontrado con ID: " + id));
    }

    private CertificadoDTO convertirADTO(Certificado c) {
        CertificadoDTO dto = new CertificadoDTO();
        dto.setId(c.getId());
        dto.setPromedioFinal(c.getPromedioFinal());
        dto.setHorasTotales(c.getHorasTotales());
        dto.setFechaEmision(c.getFechaEmision());
        dto.setActivo(c.getActivo());
        dto.setCreatedAt(c.getCreatedAt());

        if (c.getPracticante() != null) {
            dto.setPracticanteId(c.getPracticante().getId());
            if (c.getPracticante().getUsuario() != null) {
                dto.setPracticanteNombre(c.getPracticante().getUsuario().getNombre() + " " + c.getPracticante().getUsuario().getApellido());
            }
        }
        if (c.getArea() != null) {
            dto.setAreaId(c.getArea().getId());
            dto.setAreaNombre(c.getArea().getNombre());
        }
        if (c.getJefe() != null) {
            dto.setJefeId(c.getJefe().getId());
            dto.setJefeNombre(c.getJefe().getNombre() + " " + c.getJefe().getApellido());
        }
        if (c.getEmitidoPor() != null) {
            dto.setEmitidoPorNombre(c.getEmitidoPor().getNombre() + " " + c.getEmitidoPor().getApellido());
        }
        return dto;
    }
}