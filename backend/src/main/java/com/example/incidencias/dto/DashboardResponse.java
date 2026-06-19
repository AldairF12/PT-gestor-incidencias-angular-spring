package com.example.incidencias.dto;

/**
 * DTO para el endpoint de Dashboard.
 * Devuelve métricas agregadas de incidencias para la vista de administración.
 */
public record DashboardResponse(
        long total,
        long abiertas,
        long enProceso,
        long cerradas,
        long prioridadAlta,
        long prioridadMedia,
        long prioridadBaja
) {}
