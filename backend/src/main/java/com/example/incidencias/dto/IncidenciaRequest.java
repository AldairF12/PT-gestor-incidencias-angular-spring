package com.example.incidencias.dto;

import com.example.incidencias.entity.EstadoIncidencia;
import com.example.incidencias.entity.Prioridad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO para crear o actualizar una Incidencia.
 * Recibe los campos del formulario Angular con validaciones.
 */
public record IncidenciaRequest(

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 255, message = "El título no puede superar 255 caracteres")
        String titulo,

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        @NotNull(message = "La prioridad es obligatoria")
        Prioridad prioridad,

        @NotNull(message = "El estado es obligatorio")
        EstadoIncidencia estado
) {}
