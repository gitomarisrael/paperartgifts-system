package com.paperartgifts.gateway.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

@Service
public class JwtService {

    // Mismo secret que el backend — ambos deben compartirlo para que la validación funcione
    @Value("${app.jwt.secret}")
    private String secret;

    // Valida firma y expiración del token. Lanza JwtException si algo falla.
    // Retorna los Claims para que el filtro pueda extraer userId y rol.
    public Claims validarToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
