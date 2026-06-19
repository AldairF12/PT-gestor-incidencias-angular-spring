package com.example.incidencias.exception;

/**
 * Excepción lanzada cuando no se encuentra un recurso en la base de datos.
 * Mapeada a HTTP 404 por el GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
