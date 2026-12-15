package com.example.sistema_practicas.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "evaluaciones",
        indexes = {
                @Index(name = "idx_evaluaciones_practicante", columnList = "practicante_id"),
                @Index(name = "idx_evaluaciones_evaluador",  columnList = "evaluador_id"),
                @Index(name = "idx_evaluaciones_periodo",    columnList = "periodo_id"),
                @Index(name = "idx_evaluaciones_estado",     columnList = "estado")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "practicante_id", nullable = false)
    private Practicante practicante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evaluador_id", nullable = false)
    private Usuario evaluador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "periodo_id", nullable = false)
    private Periodo periodo;

    @Column(length = 1000)
    private String comentario;

    @Column(name = "fecha_evaluacion")
    private LocalDateTime fechaEvaluacion;

    /** BORRADOR (en progreso) · COMPLETADA (finalizada) · ANULADA (cancelada) */
    @Column(nullable = false, length = 30)
    private String estado = "BORRADOR";

    @Column(nullable = false)
    private Boolean activo = true;

    @OneToMany(mappedBy = "evaluacion", cascade = CascadeType.ALL)
    private List<Nota> notas = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}