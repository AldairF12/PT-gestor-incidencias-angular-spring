package com.example.incidencias.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad principal del sistema. Representa un ticket de incidencia TI.
 * Incluye auditoría automática con @CreationTimestamp y @UpdateTimestamp.
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "incidencia")
public class Incidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Prioridad prioridad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoIncidencia estado;

    /**
     * Fecha de registro generada automáticamente al crear la incidencia.
     * No se puede actualizar manualmente.
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    /**
     * Fecha de cierre, nula hasta que la incidencia pase a estado CERRADO.
     */
    @Column
    private LocalDateTime fechaCierre;

    /**
     * Timestamp de última actualización, gestionado automáticamente.
     */
    @UpdateTimestamp
    @Column
    private LocalDateTime fechaActualizacion;

    /**
     * Usuario que reportó la incidencia (FK a tabla usuario).
     * EAGER para cargar el usuario siempre con la incidencia.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /**
     * Lista de comentarios/observaciones asociadas a esta incidencia.
     * cascade ALL: al eliminar incidencia, se eliminan sus comentarios.
     */
    @OneToMany(mappedBy = "incidencia", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comentario> comentarios = new ArrayList<>();
}
