package com.example.sistema_practicas.service.impl;

import com.example.sistema_practicas.dto.*;
import com.example.sistema_practicas.entity.*;
import com.example.sistema_practicas.repository.*;
import com.example.sistema_practicas.security.CustomUserDetails;
import com.example.sistema_practicas.service.FileStorageService;
import com.example.sistema_practicas.service.NotificacionService;
import com.example.sistema_practicas.service.ObjetivoService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ObjetivoServiceImpl  implements ObjetivoService {

    private final ObjetivoRepository objetivoRepo;
    private final PracticanteRepository practicanteRepo;
    private final UsuarioRepository usuarioRepo;
    private final FileStorageService fileStorage;

    private boolean esAdmin(CustomUserDetails u) {
        return u.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
    private boolean esRrhh(CustomUserDetails u) {
        return u.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_RRHH"));
    }
    private boolean esSupervisor(CustomUserDetails u) {
        return u.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPERVISOR"));
    }
    private boolean esPracticante(CustomUserDetails u) {
        return u.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PRACTICANTE"));
    }

    private boolean puedeAcceder(Objetivo o, CustomUserDetails u) {
        if (esAdmin(u) || esRrhh(u)) return true;

        if (esSupervisor(u)) {
            if (o.getSupervisor() != null && o.getSupervisor().getId().equals(u.getId())) return true;
            if (o.getPracticante().getSupervisor() != null &&
                    o.getPracticante().getSupervisor().getId().equals(u.getId())) return true;
        }
        if (esPracticante(u)) {
            return o.getPracticante().getUsuario() != null
                    && o.getPracticante().getUsuario().getId().equals(u.getId());
        }
        return false;
    }

    @Transactional(readOnly = true)
    public List<ObjetivoDTO> listarSegunRol(CustomUserDetails u) {
        List<Objetivo> lista;
        if (esAdmin(u) || esRrhh(u)) {
            lista = objetivoRepo.listarTodosActivos();
        } else if (esSupervisor(u)) {
            lista = objetivoRepo.listarPorSupervisor(u.getId());
        } else if (esPracticante(u)) {
            Practicante p = practicanteRepo.findByUsuarioId(u.getId())
                    .orElseThrow(() -> new AccessDeniedException("Practicante no encontrado"));
            lista = objetivoRepo.findByPracticanteIdAndActivoTrueOrderByCreatedAtDesc(p.getId());
        } else {
            lista = List.of();
        }
        return lista.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ObjetivoDTO obtener(UUID id, CustomUserDetails u) {
        Objetivo o = objetivoRepo.findActivoById(id)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));
        if (!puedeAcceder(o, u)) throw new AccessDeniedException("No tiene acceso a este objetivo");
        return toDTOCompleto(o);
    }

    @Transactional
    public ObjetivoDTO crear(ObjetivoCreateDTO dto, CustomUserDetails u) {
        if (!(esAdmin(u) || esSupervisor(u) || esRrhh(u))) {
            throw new AccessDeniedException("Solo ADMIN/RRHH/SUPERVISOR puede crear objetivos");
        }

        Practicante practicante = practicanteRepo.findById(dto.getPracticanteId())
                .orElseThrow(() -> new IllegalArgumentException("Practicante no encontrado"));

        if (esSupervisor(u) && !esAdmin(u) && !esRrhh(u)) {
            boolean esSuyo = practicante.getSupervisor() != null
                    && practicante.getSupervisor().getId().equals(u.getId());
            if (!esSuyo) throw new AccessDeniedException("El practicante no está a su cargo");
        }

        Objetivo o = new Objetivo();
        o.setTitulo(dto.getTitulo().trim());
        o.setDescripcion(dto.getDescripcion());
        o.setPracticante(practicante);
        o.setCreadoPor(usuarioRepo.getReferenceById(u.getId()));
        o.setEstado(EstadoObjetivo.INICIADO);
        o.setFechaInicio(dto.getFechaInicio());
        o.setFechaLimite(dto.getFechaLimite());

        // supervisor asignado
        if (dto.getSupervisorId() != null && (esAdmin(u) || esRrhh(u))) {
            o.setSupervisor(usuarioRepo.getReferenceById(dto.getSupervisorId()));
        } else if (esSupervisor(u)) {
            o.setSupervisor(usuarioRepo.getReferenceById(u.getId()));
        } else if (practicante.getSupervisor() != null) {
            o.setSupervisor(practicante.getSupervisor());
        }

        if (dto.getChecklist() != null) {
            int orden = 0;
            for (ChecklistItemDTO c : dto.getChecklist()) {
                if (c.getDescripcion() == null || c.getDescripcion().isBlank()) continue;
                ObjetivoChecklist item = new ObjetivoChecklist();
                item.setObjetivo(o);
                item.setDescripcion(c.getDescripcion().trim());
                item.setCompletado(false);
                item.setOrden(orden++);
                o.getChecklist().add(item);
            }
        }

        return toDTO(objetivoRepo.save(o));
    }

    @Transactional
    public ObjetivoDTO actualizar(UUID id, ObjetivoCreateDTO dto, CustomUserDetails u) {
        Objetivo o = objetivoRepo.findActivoById(id)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));

        if (!(esAdmin(u) || esRrhh(u) || (esSupervisor(u) && puedeAcceder(o, u)))) {
            throw new AccessDeniedException("No puede modificar este objetivo");
        }

        if (dto.getTitulo() != null) o.setTitulo(dto.getTitulo().trim());
        if (dto.getDescripcion() != null) o.setDescripcion(dto.getDescripcion());
        if (dto.getFechaLimite() != null) o.setFechaLimite(dto.getFechaLimite());
        if (dto.getFechaInicio() != null) o.setFechaInicio(dto.getFechaInicio());

        return toDTO(objetivoRepo.save(o));
    }

    @Transactional
    public ObjetivoDTO toggleChecklist(UUID objetivoId, UUID itemId, boolean completado, CustomUserDetails u) {
        Objetivo o = objetivoRepo.findActivoById(objetivoId)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));
        if (!puedeAcceder(o, u)) throw new AccessDeniedException("Sin acceso");

        ObjetivoChecklist item = o.getChecklist().stream()
                .filter(c -> c.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item no encontrado"));

        item.setCompletado(completado);
        item.setCompletadoAt(completado ? LocalDateTime.now() : null);
        int total = o.getChecklist().size();
        int completos = (int) o.getChecklist().stream().filter(ObjetivoChecklist::getCompletado).count();
        if (total > 0 && completos == total
                && o.getEstado() != EstadoObjetivo.COMPLETADO
                && o.getEstado() != EstadoObjetivo.CANCELADO) {
            o.setEstado(EstadoObjetivo.EN_REVISION);
        } else if (completos > 0 && o.getEstado() == EstadoObjetivo.INICIADO) {
            o.setEstado(EstadoObjetivo.EN_PROCESO);
        }

        return toDTOCompleto(objetivoRepo.save(o));
    }

    @Transactional
    public ComentarioDTO comentar(UUID objetivoId, ComentarioDTO dto, CustomUserDetails u) {
        Objetivo o = objetivoRepo.findActivoById(objetivoId)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));
        if (!puedeAcceder(o, u)) throw new AccessDeniedException("Sin acceso");

        ObjetivoComentario c = new ObjetivoComentario();
        c.setObjetivo(o);
        c.setAutor(usuarioRepo.getReferenceById(u.getId()));
        c.setContenido(dto.getContenido().trim());
        o.getComentarios().add(c);
        objetivoRepo.save(o);

        return toComentarioDTO(c);
    }

    @Transactional
    public ArchivoDTO subirArchivo(UUID objetivoId, MultipartFile file, CustomUserDetails u) {
        Objetivo o = objetivoRepo.findActivoById(objetivoId)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));
        if (!puedeAcceder(o, u)) throw new AccessDeniedException("Sin acceso");

        String url = fileStorage.storeObjetivoFile(file);
        String nombre = file.getOriginalFilename();
        String ext = nombre.substring(nombre.lastIndexOf('.') + 1).toLowerCase();

        ObjetivoArchivo a = new ObjetivoArchivo();
        a.setObjetivo(o);
        a.setNombre(nombre);
        a.setArchivoUrl(url);
        a.setTipo(ext.toUpperCase());
        a.setSubidoPor(usuarioRepo.getReferenceById(u.getId()));
        o.getArchivos().add(a);
        objetivoRepo.save(o);

        return toArchivoDTO(a);
    }

    @Transactional
    public void eliminarArchivo(UUID objetivoId, UUID archivoId, CustomUserDetails u) {
        Objetivo o = objetivoRepo.findActivoById(objetivoId)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));
        if (!puedeAcceder(o, u)) throw new AccessDeniedException("Sin acceso");

        ObjetivoArchivo arch = o.getArchivos().stream()
                .filter(a -> a.getId().equals(archivoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Archivo no encontrado"));

        String url = arch.getArchivoUrl();

        o.getArchivos().remove(arch);
        objetivoRepo.save(o);

        fileStorage.deleteByUrl(url);
    }

    @Transactional
    public ObjetivoDTO calificar(UUID id, CalificarObjetivoDTO dto, CustomUserDetails u) {
        if (!(esAdmin(u) || esRrhh(u) || esSupervisor(u))) {
            throw new AccessDeniedException("Solo ADMIN/RRHH/SUPERVISOR califica");
        }
        Objetivo o = objetivoRepo.findActivoById(id)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));
        if (!puedeAcceder(o, u)) throw new AccessDeniedException("Sin acceso");

        o.setCalificacion(dto.getCalificacion());
        if (dto.getEstado() != null) {
            o.setEstado(EstadoObjetivo.valueOf(dto.getEstado().toUpperCase()));
        } else {
            o.setEstado(EstadoObjetivo.COMPLETADO);
        }
        if (o.getEstado() == EstadoObjetivo.COMPLETADO) {
            o.setFechaCompletado(LocalDateTime.now());
        }
        return toDTO(objetivoRepo.save(o));
    }

    @Transactional
    public void eliminar(UUID id, CustomUserDetails u) {
        if (!(esAdmin(u) || esSupervisor(u))) {
            throw new AccessDeniedException("Solo ADMIN/SUPERVISOR elimina");
        }
        Objetivo o = objetivoRepo.findActivoById(id)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));
        if (!puedeAcceder(o, u)) throw new AccessDeniedException("Sin acceso");
        o.setActivo(false);
        objetivoRepo.save(o);
    }

    private ObjetivoDTO toDTO(Objetivo o) {
        ObjetivoDTO d = baseDTO(o);
        return d;
    }

    private ObjetivoDTO toDTOCompleto(Objetivo o) {
        ObjetivoDTO d = baseDTO(o);
        d.setChecklist(o.getChecklist().stream().map(this::toChecklistDTO).collect(Collectors.toList()));
        d.setArchivos(o.getArchivos().stream().map(this::toArchivoDTO).collect(Collectors.toList()));
        d.setComentarios(o.getComentarios().stream().map(this::toComentarioDTO).collect(Collectors.toList()));
        return d;
    }

    private ObjetivoDTO baseDTO(Objetivo o) {
        ObjetivoDTO d = new ObjetivoDTO();
        d.setId(o.getId());
        d.setTitulo(o.getTitulo());
        d.setDescripcion(o.getDescripcion());
        d.setEstado(o.getEstado().name());
        d.setCalificacion(o.getCalificacion());
        d.setFechaInicio(o.getFechaInicio());
        d.setFechaLimite(o.getFechaLimite());
        d.setFechaCompletado(o.getFechaCompletado());
        d.setActivo(o.getActivo());
        d.setCreatedAt(o.getCreatedAt());
        d.setUpdatedAt(o.getUpdatedAt());

        if (o.getPracticante() != null) {
            d.setPracticanteId(o.getPracticante().getId());
            if (o.getPracticante().getUsuario() != null) {
                d.setPracticanteNombre(
                        o.getPracticante().getUsuario().getNombre() + " " +
                                o.getPracticante().getUsuario().getApellido());
            }
        }
        if (o.getSupervisor() != null) {
            d.setSupervisorId(o.getSupervisor().getId());
            d.setSupervisorNombre(
                    o.getSupervisor().getNombre() + " " + o.getSupervisor().getApellido());
        }

        int total = o.getChecklist().size();
        int hechos = (int) o.getChecklist().stream().filter(ObjetivoChecklist::getCompletado).count();
        d.setTotalChecklist(total);
        d.setChecklistCompletados(hechos);
        d.setPorcentajeAvance(total == 0 ? 0 : (hechos * 100) / total);
        return d;
    }

    private ChecklistItemDTO toChecklistDTO(ObjetivoChecklist c) {
        ChecklistItemDTO d = new ChecklistItemDTO();
        d.setId(c.getId());
        d.setDescripcion(c.getDescripcion());
        d.setCompletado(c.getCompletado());
        d.setOrden(c.getOrden());
        d.setCompletadoAt(c.getCompletadoAt());
        return d;
    }

    private ArchivoDTO toArchivoDTO(ObjetivoArchivo a) {
        ArchivoDTO d = new ArchivoDTO();
        d.setId(a.getId());
        d.setNombre(a.getNombre());
        d.setArchivoUrl(a.getArchivoUrl());
        d.setTipo(a.getTipo());
        d.setCreatedAt(a.getCreatedAt());
        if (a.getSubidoPor() != null) {
            d.setSubidoPorNombre(a.getSubidoPor().getNombre() + " " + a.getSubidoPor().getApellido());
        }
        return d;
    }

    private ComentarioDTO toComentarioDTO(ObjetivoComentario c) {
        ComentarioDTO d = new ComentarioDTO();
        d.setId(c.getId());
        d.setContenido(c.getContenido());
        d.setCreatedAt(c.getCreatedAt());
        if (c.getAutor() != null) {
            d.setAutorId(c.getAutor().getId());
            d.setAutorNombre(c.getAutor().getNombre() + " " + c.getAutor().getApellido());
            d.setAutorRol(c.getAutor().getRoles().stream()
                    .map(r -> r.getNombre()).findFirst().orElse(""));
        }
        return d;
    }

    @Transactional
    public ArchivoDTO reemplazarArchivo(
            UUID objetivoId,
            UUID archivoId,
            MultipartFile file,
            CustomUserDetails u
    ) {
        Objetivo o = objetivoRepo.findActivoById(objetivoId)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));
        if (!puedeAcceder(o, u)) throw new AccessDeniedException("Sin acceso");

        ObjetivoArchivo arch = o.getArchivos().stream()
                .filter(a -> a.getId().equals(archivoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Archivo no encontrado"));

        String oldUrl = arch.getArchivoUrl();
        String newUrl = fileStorage.storeObjetivoFile(file);

        String nombre = file.getOriginalFilename();
        String ext = nombre.substring(nombre.lastIndexOf('.') + 1).toLowerCase();

        arch.setArchivoUrl(newUrl);
        arch.setNombre(nombre);
        arch.setTipo(ext.toUpperCase());
        arch.setSubidoPor(usuarioRepo.getReferenceById(u.getId()));
        objetivoRepo.save(o);
        fileStorage.deleteByUrl(oldUrl);

        return toArchivoDTO(arch);
    }
    @Override
    @Transactional(readOnly = true)
    public ArchivoDescargaDTO prepararDescarga(UUID objetivoId, UUID archivoId, CustomUserDetails u) {
        Objetivo o = objetivoRepo.findActivoById(objetivoId)
                .orElseThrow(() -> new IllegalArgumentException("Objetivo no encontrado"));
        if (!puedeAcceder(o, u)) throw new AccessDeniedException("Sin acceso");

        ObjetivoArchivo arch = o.getArchivos().stream()
                .filter(a -> a.getId().equals(archivoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Archivo no encontrado"));

        Resource resource = fileStorage.loadAsResource(arch.getArchivoUrl());
        String safeName = arch.getNombre()
                .replace("\"", "")
                .replaceAll("[\\r\\n]", "");

        String ct = switch (arch.getTipo().toUpperCase()) {
            case "PDF"  -> "application/pdf";
            case "PNG"  -> "image/png";
            default     -> "image/jpeg";
        };

        ArchivoDescargaDTO d = new ArchivoDescargaDTO();
        d.setResource(resource);
        d.setFilename(safeName);
        d.setContentType(ct);
        return d;
    }

    @Override
    @Transactional(readOnly = true)
    public ObjetivoPreviewDTO previewDesdeObjetivos(
            UUID practicanteId, LocalDate desde, LocalDate hasta, List<UUID> includeIds) {

        List<Objetivo> objetivos = objetivoRepo
                .findByPracticanteIdAndActivoTrueOrderByCreatedAtDesc(practicanteId);

        List<Objetivo> elegibles = objetivos.stream()
                .filter(o -> o.getEstado() == EstadoObjetivo.COMPLETADO)
                .filter(o -> o.getCalificacion() != null)
                .toList();

        List<Objetivo> seleccionados;
        if (includeIds != null && !includeIds.isEmpty()) {
            Set<UUID> ids = new HashSet<>(includeIds);
            seleccionados = elegibles.stream()
                    .filter(o -> ids.contains(o.getId()))
                    .toList();
        } else {
            seleccionados = elegibles.stream()
                    .filter(o -> {
                        LocalDate ref = o.getFechaLimite() != null
                                ? o.getFechaLimite()
                                : (o.getFechaCompletado() != null ? o.getFechaCompletado().toLocalDate() : null);
                        if (ref == null) return false;
                        if (desde != null && ref.isBefore(desde)) return false;
                        if (hasta != null && ref.isAfter(hasta)) return false;
                        return true;
                    })
                    .toList();
        }

        BigDecimal promedio = BigDecimal.ZERO;
        if (!seleccionados.isEmpty()) {
            BigDecimal sum = seleccionados.stream()
                    .map(Objetivo::getCalificacion)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            promedio = sum.divide(
                    BigDecimal.valueOf(seleccionados.size()), 2, RoundingMode.HALF_UP);
        }

        ObjetivoPreviewDTO out = new ObjetivoPreviewDTO();
        out.setCantidad(seleccionados.size());
        out.setPromedio(promedio);
        out.setObjetivos(seleccionados.stream().map(o -> {
            ObjetivoPreviewDTO.Item i = new ObjetivoPreviewDTO.Item();
            i.setId(o.getId());
            i.setTitulo(o.getTitulo());
            i.setFechaLimite(o.getFechaLimite());
            i.setCalificacion(o.getCalificacion());
            i.setEstado(o.getEstado().name());
            return i;
        }).toList());
        return out;
    }
}