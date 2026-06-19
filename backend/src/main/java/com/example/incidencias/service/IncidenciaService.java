package com.example.incidencias.service;

import com.example.incidencias.dto.*;
import com.example.incidencias.entity.*;
import com.example.incidencias.exception.ResourceNotFoundException;
import com.example.incidencias.repository.ComentarioRepository;
import com.example.incidencias.repository.IncidenciaRepository;
import com.example.incidencias.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de negocio para la gestión de Incidencias.
 * Contiene toda la lógica: filtros, ciclo de vida, comentarios y métricas del dashboard.
 *
 * @Transactional garantiza consistencia en operaciones que modifican datos.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ComentarioRepository comentarioRepository;

    // ==========================================
    //  CRUD de Incidencias
    // ==========================================

    /**
     * Crea una nueva incidencia y la asocia al usuario autenticado.
     */
    public IncidenciaResponse crear(IncidenciaRequest request, String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));

        Incidencia inc = new Incidencia();
        inc.setTitulo(request.titulo());
        inc.setDescripcion(request.descripcion());
        inc.setPrioridad(request.prioridad());
        inc.setEstado(request.estado() != null ? request.estado() : EstadoIncidencia.ABIERTO);
        inc.setUsuario(usuario);

        return IncidenciaResponse.fromEntity(incidenciaRepository.save(inc));
    }

    /**
     * Lista todas las incidencias con filtros opcionales por estado y prioridad.
     *
     * @param estado    filtro por estado (puede ser null para no filtrar)
     * @param prioridad filtro por prioridad (puede ser null para no filtrar)
     */
    @Transactional(readOnly = true)
    public List<IncidenciaResponse> listar(EstadoIncidencia estado, Prioridad prioridad) {
        List<Incidencia> incidencias;

        if (estado != null && prioridad != null) {
            incidencias = incidenciaRepository.findByEstadoAndPrioridad(estado, prioridad);
        } else if (estado != null) {
            incidencias = incidenciaRepository.findByEstado(estado);
        } else if (prioridad != null) {
            incidencias = incidenciaRepository.findByPrioridad(prioridad);
        } else {
            incidencias = incidenciaRepository.findAll();
        }

        return incidencias.stream().map(IncidenciaResponse::fromEntity).toList();
    }

    /**
     * Obtiene el detalle completo de una incidencia por su ID.
     */
    @Transactional(readOnly = true)
    public IncidenciaResponse obtenerPorId(Long id) {
        return IncidenciaResponse.fromEntity(
                incidenciaRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Incidencia no encontrada con id: " + id))
        );
    }

    /**
     * Actualiza los datos de una incidencia.
     * Si el estado cambia a CERRADO, registra automáticamente la fechaCierre.
     */
    public IncidenciaResponse actualizar(Long id, IncidenciaRequest request) {
        Incidencia inc = incidenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incidencia no encontrada con id: " + id));

        inc.setTitulo(request.titulo());
        inc.setDescripcion(request.descripcion());
        inc.setPrioridad(request.prioridad());

        // Lógica de cierre automático: al pasar a CERRADO se registra la fecha
        if (request.estado() == EstadoIncidencia.CERRADO && inc.getEstado() != EstadoIncidencia.CERRADO) {
            inc.setFechaCierre(LocalDateTime.now());
        } else if (request.estado() != EstadoIncidencia.CERRADO) {
            inc.setFechaCierre(null); // Reabrir limpia la fecha de cierre
        }
        inc.setEstado(request.estado());

        return IncidenciaResponse.fromEntity(incidenciaRepository.save(inc));
    }

    /**
     * Elimina una incidencia por ID (solo ADMIN, controlado en SecurityConfig).
     */
    public void eliminar(Long id) {
        if (!incidenciaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Incidencia no encontrada con id: " + id);
        }
        incidenciaRepository.deleteById(id);
    }

    // ==========================================
    //  Comentarios
    // ==========================================

    /**
     * Agrega un comentario a una incidencia existente.
     */
    public ComentarioResponse agregarComentario(Long incidenciaId, ComentarioRequest request, String username) {
        Incidencia incidencia = incidenciaRepository.findById(incidenciaId)
                .orElseThrow(() -> new ResourceNotFoundException("Incidencia no encontrada con id: " + incidenciaId));

        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));

        Comentario comentario = new Comentario();
        comentario.setComentario(request.comentario());
        comentario.setIncidencia(incidencia);
        comentario.setUsuario(usuario);

        return ComentarioResponse.fromEntity(comentarioRepository.save(comentario));
    }

    /**
     * Lista todos los comentarios de una incidencia, ordenados por fecha ascendente.
     */
    @Transactional(readOnly = true)
    public List<ComentarioResponse> listarComentarios(Long incidenciaId) {
        if (!incidenciaRepository.existsById(incidenciaId)) {
            throw new ResourceNotFoundException("Incidencia no encontrada con id: " + incidenciaId);
        }
        return comentarioRepository.findByIncidenciaIdOrderByFechaAsc(incidenciaId)
                .stream().map(ComentarioResponse::fromEntity).toList();
    }

    // ==========================================
    //  Dashboard
    // ==========================================

    /**
     * Genera métricas agregadas para el dashboard.
     * Consultas por estado y prioridad directamente en la BD (eficiente).
     */
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        long total = incidenciaRepository.count();
        long abiertas = incidenciaRepository.countByEstado(EstadoIncidencia.ABIERTO);
        long enProceso = incidenciaRepository.countByEstado(EstadoIncidencia.EN_PROCESO);
        long cerradas = incidenciaRepository.countByEstado(EstadoIncidencia.CERRADO);
        long alta = incidenciaRepository.countByPrioridad(Prioridad.ALTA);
        long media = incidenciaRepository.countByPrioridad(Prioridad.MEDIA);
        long baja = incidenciaRepository.countByPrioridad(Prioridad.BAJA);

        return new DashboardResponse(total, abiertas, enProceso, cerradas, alta, media, baja);
    }
}
