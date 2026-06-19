package com.example.incidencias.repository;

import com.example.incidencias.entity.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para la entidad Comentario.
 */
@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    /**
     * Obtiene todos los comentarios de una incidencia, ordenados cronológicamente.
     */
    List<Comentario> findByIncidenciaIdOrderByFechaAsc(Long incidenciaId);
}
