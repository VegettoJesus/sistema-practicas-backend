package com.example.sistema_practicas.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(
        name = "feriados",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_feriados_nombre", columnNames = "nombre")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Feriado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "fecha")
    private LocalDate fecha;

    @Column(name = "mes")
    private Integer mes;

    @Column(name = "dia")
    private Integer dia;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 50)
    private String tipo; // Ej: NACIONAL, RELIGIOSO, CIVICO

    @Column(nullable = false)
    private Boolean recurrente = false;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fin")
    private LocalTime horaFin;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}