package com.paperartgifts.backend.shared.config;

import com.paperartgifts.backend.shared.security.GatewayHeadersFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration      // Le dice a Spring que esta clase define Beans de configuración
@EnableWebSecurity  // Activa Spring Security en la aplicación
@EnableMethodSecurity // Habilita @PreAuthorize en controllers y services
public class SecurityConfig {

    // Spring inyecta automáticamente el GatewayHeadersFilter que creamos en BACK-08
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
            GatewayHeadersFilter gatewayFilter) throws Exception {

        http
            // Desactivar CSRF porque usamos cookies httpOnly gestionadas por el Gateway
            // CSRF protege formularios HTML clásicos; en APIs REST con cookies SameSite=Strict no es necesario
            .csrf(csrf -> csrf.disable())

            // No guardar sesión en el servidor — cada request se autentica con el JWT via Gateway
            // STATELESS = Spring no crea ni busca HttpSession, lo que mejora escalabilidad
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Registrar nuestro filtro ANTES del filtro de autenticación estándar de Spring
            // Así el SecurityContext ya está cargado cuando Spring evalúa los permisos
            .addFilterBefore(gatewayFilter, UsernamePasswordAuthenticationFilter.class)

            .authorizeHttpRequests(auth -> auth
                // Rutas públicas: no requieren token ni headers del Gateway
                .requestMatchers(
                    "/auth/**",
                    "/health",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()

                // Catálogo público: cualquier visitante puede ver productos y categorías
                // En producción el Gateway igual pasa estas peticiones al backend sin bloquear
                .requestMatchers(org.springframework.http.HttpMethod.GET,
                    "/categorias",
                    "/productos",
                    "/productos/search",
                    "/productos/{id}"
                ).permitAll()

                // Cualquier otra ruta requiere que el GatewayHeadersFilter haya cargado el SecurityContext
                .anyRequest().authenticated()
            );

        return http.build();
    }

    // Bean global de BCrypt para hashear contraseñas al registrar usuarios y verificarlas en login
    // El número 10 es el "strength" (costo de cómputo): 2^10 iteraciones
    // Más alto = más seguro pero más lento; 10 es el balance recomendado para producción
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
