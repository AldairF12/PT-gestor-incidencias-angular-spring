package com.example.incidencias.repository;

import com.example.incidencias.entity.EstadoIncidencia;
import com.example.incidencias.entity.Incidencia;
import com.example.incidencias.entity.Prioridad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para la entidad Incidencia.
 * Incluye consultas para filtros y dashboard.
 */
@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {

    /**
     * Filtra incidencias por estado.
     */
    List<Incidencia> findByEstado(EstadoIncidencia estado);

    /**
     * Filtra incidencias por prioridad.
     */
    List<Incidencia> findByPrioridad(Prioridad prioridad);

    /**
     * Filtra incidencias por estado y prioridad simultáneamente.
     */
    List<Incidencia> findByEstadoAndPrioridad(EstadoIncidencia estado, Prioridad prioridad);

    /**
     * Conteo por estado para el Dashboard.
     */
    long countByEstado(EstadoIncidencia estado);

    /**
     * Conteo por prioridad para el Dashboard.
     */
    long countByPrioridad(Prioridad prioridad);

    /**
     * Incidencias de un usuario específico.
     */
    List<Incidencia> findByUsuarioId(Long usuarioId);
}
