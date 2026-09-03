package com.paperartgifts.gateway.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

// Rate limiting en memoria por IP — sin Redis, apto para desarrollo y despliegues simples
@Component
public class RateLimitFilter implements GlobalFilter, Ordered {

    // Un bucket por IP — se crea la primera vez que la IP hace una request
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String ip = obtenerIp(exchange);
        Bucket bucket = buckets.computeIfAbsent(ip, this::crearBucket);

        if (bucket.tryConsume(1)) {
            return chain.filter(exchange);
        }

        // Se excedieron 100 requests/minuto para esta IP
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        return exchange.getResponse().setComplete();
    }

    // Se ejecuta después del JwtGatewayFilter (orden 0 > -1)
    @Override
    public int getOrder() {
        return 0;
    }

    // 100 tokens por minuto — cada request consume 1 token
    // Los tokens se recargan gradualmente (1.67 tokens/segundo)
    private Bucket crearBucket(String ip) {
        Bandwidth limite = Bandwidth.builder()
                .capacity(100)
                .refillGreedy(100, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limite).build();
    }

    // X-Forwarded-For llega cuando hay un proxy delante; remoteAddress es el fallback directo
    private String obtenerIp(ServerWebExchange exchange) {
        String forwarded = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            // X-Forwarded-For puede contener lista de IPs separadas por coma — tomamos la primera
            return forwarded.split(",")[0].trim();
        }
        var address = exchange.getRequest().getRemoteAddress();
        return address != null ? address.getAddress().getHostAddress() : "unknown";
    }
}
