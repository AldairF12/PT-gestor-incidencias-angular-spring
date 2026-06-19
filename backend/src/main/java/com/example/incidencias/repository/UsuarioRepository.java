package com.example.incidencias.repository;

import com.example.incidencias.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad Usuario.
 * Provee acceso a la tabla "usuario" y métodos de consulta derivados.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca un usuario por su nombre de usuario. Usado en Spring Security.
     */
    Optional<Usuario> findByUsername(String username);

    /**
     * Comprueba si ya existe un usuario con ese username (para el registro).
     */
    boolean existsByUsername(String username);
}
