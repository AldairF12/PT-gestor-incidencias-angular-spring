package com.example.incidencias.dto;

/**
 * DTO de respuesta al login exitoso. Contiene el token JWT y datos básicos del usuario.
 */
public record LoginResponse(
        String token,
        String username,
        String rol
) {}
