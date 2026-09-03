package com.paperartgifts.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

// CORS se configura en el gateway, no en el backend.
// El backend nunca recibe requests directos del navegador — solo los del gateway.
@Configuration
public class CorsConfig {

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // allowedOriginPatterns con * es compatible con allowCredentials=true
        // y acepta cualquier origen (Postman, Swagger, React dev server)
        config.setAllowedOriginPatterns(List.of("*"));

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Permitir todos los headers que el cliente pueda enviar
        config.setAllowedHeaders(List.of("*"));

        // Obligatorio para que el navegador envíe cookies httpOnly automáticamente
        config.setAllowCredentials(true);

        // Cache del preflight OPTIONS — el navegador no vuelve a preguntar por 1 hora
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Aplica a todas las rutas del gateway
        source.registerCorsConfiguration("/**", config);

        return new CorsWebFilter(source);
    }
}
