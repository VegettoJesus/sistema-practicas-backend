package com.example.sistema_practicas.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "notas",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_nota_evaluacion_criterio",
                        columnNames = {"evaluacion_id", "criterio_id"}
                )
        },
        indexes = {
                @Index(name = "idx_notas_evaluacion", columnList = "evaluacion_id"),
                @Index(name = "idx_notas_criterio", columnList = "criterio_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evaluacion_id", nullable = false)
    private Evaluacion evaluacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criterio_id", nullable = false)
    private CriterioEvaluacion criterio;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal puntaje;

    @Column(name = "peso_aplicado", nullable = false, precision = 5, scale = 2)
    private BigDecimal pesoAplicado;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}