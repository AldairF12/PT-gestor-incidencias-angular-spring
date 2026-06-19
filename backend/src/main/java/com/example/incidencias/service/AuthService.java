package com.example.incidencias.service;

import com.example.incidencias.dto.LoginRequest;
import com.example.incidencias.dto.LoginResponse;
import com.example.incidencias.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

/**
 * Servicio de autenticación. Valida credenciales y genera el token JWT.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    /**
     * Autentica al usuario y devuelve el token JWT.
     * Si las credenciales son incorrectas, AuthenticationManager lanza BadCredentialsException
     * que es capturada por el GlobalExceptionHandler.
     */
    public LoginResponse login(LoginRequest request) {
        // Delegar la autenticación al AuthenticationManager de Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        // Cargar los detalles completos del usuario para generar el token
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());
        String token = jwtUtil.generateToken(userDetails);

        // Extraer el rol (formato: "ROLE_ADMIN" → "ADMIN")
        String rol = userDetails.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("");

        return new LoginResponse(token, request.username(), rol);
    }
}
