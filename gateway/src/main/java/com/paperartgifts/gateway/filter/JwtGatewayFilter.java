package com.paperartgifts.gateway.filter;

import com.paperartgifts.gateway.config.AppProperties;
import com.paperartgifts.gateway.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

// GlobalFilter se aplica a TODAS las rutas — el orden bajo (-1) lo ejecuta antes que los filtros de Gateway
@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {

    private final JwtService jwtService;
    private final AppProperties appProperties;

    // AntPathMatcher soporta wildcards: /api/auth/** cubre /api/auth/login, /api/auth/refresh, etc.
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtGatewayFilter(JwtService jwtService, AppProperties appProperties) {
        this.jwtService = jwtService;
        this.appProperties = appProperties;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        // Rutas públicas pasan sin validación
        if (esRutaPublica(path)) {
            return chain.filter(exchange);
        }

        // Leer la cookie access_token (enviada automáticamente por el navegador)
        HttpCookie cookie = exchange.getRequest().getCookies().getFirst("access_token");

        if (cookie == null) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        try {
            Claims claims = jwtService.validarToken(cookie.getValue());

            // subject = userId (String guardado como subject en el backend)
            String userId = claims.getSubject();
            // rol = "ADMIN" | "VENDEDOR" | "CLIENTE"
            String rol = claims.get("rol", String.class);

            // Mutamos el request para agregar los headers que el backend espera leer
            // El backend confía en estos headers porque solo el gateway puede enviarlos
            ServerHttpRequest requestConHeaders = exchange.getRequest().mutate()
                    .header("X-User-Id", userId)
                    .header("X-User-Role", rol)
                    .build();

            return chain.filter(exchange.mutate().request(requestConHeaders).build());

        } catch (JwtException e) {
            // Token inválido, expirado o con firma incorrecta
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    // Prioridad alta — se ejecuta antes que los filtros de routing de Spring Cloud Gateway
    @Override
    public int getOrder() {
        return -1;
    }

    private boolean esRutaPublica(String path) {
        return appProperties.getPublicRoutes().stream()
                .anyMatch(patron -> pathMatcher.match(patron, path));
    }
}
