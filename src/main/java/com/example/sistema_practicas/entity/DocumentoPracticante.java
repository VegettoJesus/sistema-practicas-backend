package com.example.sistema_practicas.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "documentos_practicante")
@Getter
@Setter
@NoArgsConstructor
public class DocumentoPracticante {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "practicante_id", nullable = false)
    private Practicante practicante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_documentos_id", nullable = false)
    private TipoDocumento tipoDocumento;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length = 500)
    private String archivoUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subido_por")
    private Usuario subidoPor;

    @CreationTimestamp
    @Column(name = "fecha_subida", updatable = false)
    private LocalDateTime fechaSubida;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "estado_aprobacion", length = 20)
    private String estadoAprobacion;   // PENDIENTE, APROBADO, RECHAZADO

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aprobado_por")
    private Usuario aprobadoPor;

    @Column(name = "fecha_aprobacion")
    private LocalDateTime fechaAprobacion;

    @Column(name = "comentario_aprobacion", length = 500)
    private String comentarioAprobacion;
}