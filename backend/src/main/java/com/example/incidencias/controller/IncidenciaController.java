package com.example.incidencias.controller;

import com.example.incidencias.dto.*;
import com.example.incidencias.entity.EstadoIncidencia;
import com.example.incidencias.entity.Prioridad;
import com.example.incidencias.service.IncidenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de Incidencias.
 * Usa @AuthenticationPrincipal para obtener el usuario autenticado del contexto de seguridad.
 *
 * Endpoints:
 *  GET    /api/incidencias                    → listar (con filtros opcionales)
 *  GET    /api/incidencias/dashboard          → métricas del dashboard
 *  GET    /api/incidencias/{id}               → detalle de una incidencia
 *  POST   /api/incidencias                    → crear
 *  PUT    /api/incidencias/{id}               → actualizar
 *  DELETE /api/incidencias/{id}               → eliminar (solo ADMIN)
 *  POST   /api/incidencias/{id}/comentarios   → agregar comentario
 *  GET    /api/incidencias/{id}/comentarios   → listar comentarios
 */
@RestController
@RequestMapping("/api/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    @GetMapping
    public ResponseEntity<List<IncidenciaResponse>> listar(
            @RequestParam(required = false) EstadoIncidencia estado,
            @RequestParam(required = false) Prioridad prioridad
    ) {
        return ResponseEntity.ok(incidenciaService.listar(estado, prioridad));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> dashboard() {
        return ResponseEntity.ok(incidenciaService.getDashboard());
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidenciaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(incidenciaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<IncidenciaResponse> crear(
            @Valid @RequestBody IncidenciaRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        IncidenciaResponse creada = incidenciaService.crear(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncidenciaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody IncidenciaRequest request
    ) {
        return ResponseEntity.ok(incidenciaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        incidenciaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/comentarios")
    public ResponseEntity<ComentarioResponse> agregarComentario(
            @PathVariable Long id,
            @Valid @RequestBody ComentarioRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        ComentarioResponse comentario = incidenciaService.agregarComentario(id, request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(comentario);
    }

    @GetMapping("/{id}/comentarios")
    public ResponseEntity<List<ComentarioResponse>> listarComentarios(@PathVariable Long id) {
        return ResponseEntity.ok(incidenciaService.listarComentarios(id));
    }
}
