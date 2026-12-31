package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.CriterioEvaluacionDTO;
import com.example.sistema_practicas.entity.Area;
import com.example.sistema_practicas.entity.CriterioEvaluacion;
import com.example.sistema_practicas.repository.AreaRepository;
import com.example.sistema_practicas.repository.CriterioEvaluacionRepository;
import com.example.sistema_practicas.service.CriterioEvaluacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CriterioEvaluacionServiceImpl implements CriterioEvaluacionService {

    private final CriterioEvaluacionRepository criterioRepository;
    private final AreaRepository areaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CriterioEvaluacionDTO> listarTodos() {
        return criterioRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CriterioEvaluacionDTO> listarGlobales() {
        return criterioRepository.findGlobales().stream()
                .map(this::convertirADTO)
                .toList();
    }

    // También actualizar listarPorArea para que traiga "del área + globales"
    @Override
    @Transactional(readOnly = true)
    public List<CriterioEvaluacionDTO> listarPorArea(UUID areaId) {
        return criterioRepository.findByAreaIdOrGlobal(areaId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CriterioEvaluacionDTO obtenerPorId(UUID id) {
        return convertirADTO(buscarPorId(id));
    }

    @Override
    public CriterioEvaluacionDTO crear(CriterioEvaluacionDTO dto) {
        validarDatos(dto, null);

        CriterioEvaluacion criterio = new CriterioEvaluacion();
        mapearDatos(criterio, dto);

        return convertirADTO(criterioRepository.save(criterio));
    }

    @Override
    public CriterioEvaluacionDTO actualizar(UUID id, CriterioEvaluacionDTO dto) {
        CriterioEvaluacion criterio = buscarPorId(id);
        validarDatos(dto, id);

        if (id.equals(dto.getParentId())) {
            throw new IllegalArgumentException("Un criterio no puede ser su propio padre");
        }

        mapearDatos(criterio, dto);

        return convertirADTO(criterioRepository.save(criterio));
    }

    @Override
    public void eliminar(UUID id) {
        CriterioEvaluacion criterio = buscarPorId(id);
        criterio.setActivo(false);
        criterioRepository.save(criterio);
    }

    private void validarDatos(CriterioEvaluacionDTO dto, UUID idActual) {
        String nombre = dto.getNombre().trim();
        UUID areaId = dto.getAreaId();

        if (idActual == null) {
            // Ahora la validación de duplicado también contempla el caso "sin área"
            if (criterioRepository.existsByNombreIgnoreCaseAndArea(areaId, nombre)) {
                throw new IllegalArgumentException(
                        "Ya existe un criterio con ese nombre " +
                                (areaId == null ? "en los criterios globales" : "en esta área"));
            }
        }
    }

    private void mapearDatos(CriterioEvaluacion criterio, CriterioEvaluacionDTO dto) {
        criterio.setNombre(dto.getNombre().trim());
        criterio.setDescripcion(dto.getDescripcion());
        criterio.setPeso(dto.getPeso());
        criterio.setAutoFillSource(dto.getAutoFillSource());

        if (dto.getActivo() != null) {
            criterio.setActivo(dto.getActivo());
        }

        if (dto.getAreaId() != null) {
            Area area = areaRepository.findById(dto.getAreaId())
                    .orElseThrow(() -> new IllegalArgumentException("Área no encontrada"));
            criterio.setArea(area);
        } else {
            criterio.setArea(null);
        }

        if (dto.getParentId() != null) {
            CriterioEvaluacion parent = buscarPorId(dto.getParentId());
            criterio.setParent(parent);
        } else {
            criterio.setParent(null);
        }
    }

    private CriterioEvaluacion buscarPorId(UUID id) {
        return criterioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Criterio no encontrado con ID: " + id));
    }

    private CriterioEvaluacionDTO convertirADTO(CriterioEvaluacion criterio) {
        CriterioEvaluacionDTO dto = new CriterioEvaluacionDTO();
        dto.setId(criterio.getId());
        dto.setNombre(criterio.getNombre());
        dto.setDescripcion(criterio.getDescripcion());
        dto.setPeso(criterio.getPeso());
        dto.setActivo(criterio.getActivo());
        dto.setCreatedAt(criterio.getCreatedAt());
        dto.setAutoFillSource(criterio.getAutoFillSource());
        if (criterio.getArea() != null) {
            dto.setAreaId(criterio.getArea().getId());
            dto.setAreaNombre(criterio.getArea().getNombre());
        }

        if (criterio.getParent() != null) {
            dto.setParentId(criterio.getParent().getId());
            dto.setParentNombre(criterio.getParent().getNombre());
        }

        return dto;
    }

}