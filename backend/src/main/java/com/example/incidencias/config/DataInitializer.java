package com.example.incidencias.config;

import com.example.incidencias.entity.*;
import com.example.incidencias.repository.IncidenciaRepository;
import com.example.incidencias.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Inicializador de datos de prueba al arrancar la aplicación.
 * Crea usuarios por defecto (ADMIN y SOPORTE) e incidencias de ejemplo
 * si la base de datos está vacía.
 *
 * Credenciales por defecto:
 *  - admin / admin123
 *  - soporte / soporte123
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            log.info("Inicializando datos de prueba...");

            // Crear usuario ADMIN
            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRol(Rol.ADMIN);
            usuarioRepository.save(admin);

            // Crear usuario SOPORTE
            Usuario soporte = new Usuario();
            soporte.setUsername("soporte");
            soporte.setPassword(passwordEncoder.encode("soporte123"));
            soporte.setRol(Rol.SOPORTE);
            usuarioRepository.save(soporte);

            // Crear incidencias de ejemplo
            crearIncidencia(admin, "Servidor de producción caído",
                    "El servidor principal no responde desde las 14:00. Afecta a todos los usuarios del sistema ERP.",
                    Prioridad.ALTA, EstadoIncidencia.ABIERTO);

            crearIncidencia(soporte, "Error de acceso al módulo de reportes",
                    "Los usuarios del área de contabilidad no pueden acceder al módulo de generación de reportes PDF.",
                    Prioridad.MEDIA, EstadoIncidencia.EN_PROCESO);

            crearIncidencia(admin, "Lentitud en la red del piso 3",
                    "Se reporta lentitud en la conexión de red en las oficinas del tercer piso.",
                    Prioridad.BAJA, EstadoIncidencia.ABIERTO);

            crearIncidencia(soporte, "Actualización de antivirus fallida",
                    "El antivirus corporativo no se actualizó correctamente en 15 equipos del área de ventas.",
                    Prioridad.MEDIA, EstadoIncidencia.CERRADO);

            crearIncidencia(admin, "Falla en backup nocturno",
                    "El proceso de backup programado falló a las 02:00. No se creó respaldo de la base de datos.",
                    Prioridad.ALTA, EstadoIncidencia.EN_PROCESO);

            log.info("Datos de prueba creados exitosamente.");
            log.info("Credenciales: admin/admin123 | soporte/soporte123");
        }
    }

    private void crearIncidencia(Usuario usuario, String titulo, String descripcion,
                                  Prioridad prioridad, EstadoIncidencia estado) {
        Incidencia inc = new Incidencia();
        inc.setTitulo(titulo);
        inc.setDescripcion(descripcion);
        inc.setPrioridad(prioridad);
        inc.setEstado(estado);
        inc.setUsuario(usuario);
        incidenciaRepository.save(inc);
    }
}
