package com.example.incidencias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para el login. Recibe credenciales del cliente.
 */
public record LoginRequest(
        @NotBlank(message = "El username es obligatorio")
        @Size(max = 50, message = "Username máximo 50 caracteres")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {}
