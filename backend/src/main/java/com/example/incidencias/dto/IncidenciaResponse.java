package com.example.incidencias.dto;

import com.example.incidencias.entity.EstadoIncidencia;
import com.example.incidencias.entity.Incidencia;
import com.example.incidencias.entity.Prioridad;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de respuesta para una Incidencia. Evita exponer la entidad JPA directamente
 * y previene ciclos de serialización JSON.
 */
public record IncidenciaResponse(
        Long id,
        String titulo,
        String descripcion,
        Prioridad prioridad,
        EstadoIncidencia estado,
        LocalDateTime fechaRegistro,
        LocalDateTime fechaCierre,
        LocalDateTime fechaActualizacion,
        String usuarioUsername,
        Long usuarioId,
        List<ComentarioResponse> comentarios
) {
    /**
     * Factory method: construye el DTO desde la entidad JPA.
     */
    public static IncidenciaResponse fromEntity(Incidencia inc) {
        List<ComentarioResponse> comentariosDto = inc.getComentarios() == null
                ? List.of()
                : inc.getComentarios().stream().map(ComentarioResponse::fromEntity).toList();

        return new IncidenciaResponse(
                inc.getId(),
                inc.getTitulo(),
                inc.getDescripcion(),
                inc.getPrioridad(),
                inc.getEstado(),
                inc.getFechaRegistro(),
                inc.getFechaCierre(),
                inc.getFechaActualizacion(),
                inc.getUsuario().getUsername(),
                inc.getUsuario().getId(),
                comentariosDto
        );
    }
}
