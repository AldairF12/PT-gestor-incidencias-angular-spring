package com.example.incidencias.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entidad Comentario. Representa una observación/bitácora de una Incidencia.
 * Relación N:1 con Incidencia.
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "comentario")
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String comentario;

    /**
     * Fecha de creación del comentario, generada automáticamente.
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    /**
     * Incidencia a la que pertenece este comentario.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incidencia_id", nullable = false)
    private Incidencia incidencia;

    /**
     * Usuario que escribió el comentario.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
}
