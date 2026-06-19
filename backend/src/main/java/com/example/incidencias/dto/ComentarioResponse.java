package com.example.incidencias.dto;

import com.example.incidencias.entity.Comentario;

import java.time.LocalDateTime;

/**
 * DTO de respuesta para un Comentario individual.
 */
public record ComentarioResponse(
        Long id,
        String comentario,
        LocalDateTime fecha,
        String usuarioUsername
) {
    /**
     * Factory method desde la entidad JPA.
     */
    public static ComentarioResponse fromEntity(Comentario c) {
        return new ComentarioResponse(
                c.getId(),
                c.getComentario(),
                c.getFecha(),
                c.getUsuario().getUsername()
        );
    }
}
