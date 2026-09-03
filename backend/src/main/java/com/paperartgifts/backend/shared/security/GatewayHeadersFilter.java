package com.paperartgifts.backend.shared.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtro que convierte los headers del Gateway en una sesión de seguridad de Spring.
 *
 * Flujo completo:
 *   Cliente → Gateway (valida JWT, extrae userId y rol) → Backend (este filtro lo recibe)
 *
 * El Gateway ya validó el JWT antes de que la request llegue aquí.
 * Este filtro solo lee los headers que el Gateway inyectó y construye el SecurityContext
 * para que @PreAuthorize y SecurityContextHolder funcionen en el resto de la app.
 *
 * OncePerRequestFilter garantiza que este filtro se ejecuta exactamente una vez por request,
 * aunque Spring registre el filtro en múltiples lugares de la cadena.
 */
@Component
public class GatewayHeadersFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        // El Gateway inyecta estos headers después de validar el JWT
        String userId = request.getHeader("X-User-Id");
        String userRole = request.getHeader("X-User-Role");

        // Si ambos headers están presentes, la request viene autenticada desde el Gateway
        if (userId != null && userRole != null) {

            // Spring Security requiere el prefijo "ROLE_" para que @PreAuthorize("hasRole('ADMIN')") funcione
            List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + userRole)
            );

            // UsernamePasswordAuthenticationToken con 3 argumentos = autenticación exitosa
            // principal = userId (disponible luego con SecurityContextHolder.getContext().getAuthentication().getPrincipal())
            // credentials = null (el Gateway ya validó, no necesitamos la contraseña aquí)
            UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userId, null, authorities);

            // Registrar la autenticación en el contexto de seguridad de este hilo
            // A partir de aquí, @PreAuthorize y hasRole() ya funcionan en controllers y services
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        // Pasar la request al siguiente filtro o al controller si ya no hay más filtros
        chain.doFilter(request, response);
    }
}
