package com.paperartgifts.backend.auth.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Limita los intentos de login por IP para proteger contra ataques de fuerza bruta.
// Usa Bucket4j en memoria (sin Redis) — simple y suficiente para un solo servidor.
// ConcurrentHashMap garantiza acceso seguro desde múltiples threads simultáneos.
@Component
public class LoginRateLimiter {

    // Un bucket por IP — cada IP tiene su propio contador independiente
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    // Verifica si la IP puede hacer un intento de login.
    // Retorna true si se permite, false si ya superó el límite.
    public boolean intentoPermitido(String ip) {
        // computeIfAbsent: si la IP no tiene bucket aún, crea uno nuevo
        Bucket bucket = buckets.computeIfAbsent(ip, this::crearBucket);

        // tryConsume(1): intenta gastar 1 token del bucket
        // Si quedan tokens → retorna true y los descuenta
        // Si el bucket está vacío → retorna false sin bloquear el hilo
        return bucket.tryConsume(1);
    }

    // Crea un bucket con las reglas de limite para una IP nueva.
    // Bandwidth define la capacidad y la velocidad de recarga del bucket.
    private Bucket crearBucket(String ip) {
        Bandwidth limite = Bandwidth.builder()
                // Máximo 5 intentos acumulados por IP
                .capacity(5)
                // El bucket se recarga completamente cada 15 minutos
                // Después de 15 min sin intentos (o tras el período), vuelven los 5 tokens
                .refillIntervally(5, Duration.ofMinutes(15))
                .build();

        return Bucket.builder()
                .addLimit(limite)
                .build();
    }
}
