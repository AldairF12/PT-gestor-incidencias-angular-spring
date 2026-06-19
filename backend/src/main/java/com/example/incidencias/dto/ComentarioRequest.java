package com.example.incidencias.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO para agregar un comentario a una incidencia.
 */
public record ComentarioRequest(
        @NotBlank(message = "El comentario no puede estar vacío")
        String comentario
) {}
