package com.paperartgifts.backend.auth.service;

import com.paperartgifts.backend.auth.model.RefreshToken;
import com.paperartgifts.backend.auth.model.Usuario;
import com.paperartgifts.backend.auth.repository.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Service
public class TokenService {

    // @Value inyecta el valor desde application.properties / application-dev.properties
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-expiration-ms}")
    private long accessExpirationMs;

    @Value("${app.jwt.refresh-expiration-days}")
    private long refreshExpirationDays;

    private final RefreshTokenRepository refreshTokenRepository;

    public TokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    // ---------------------------------------------------------------
    // ACCESS TOKEN — JWT de corta duración (15 minutos)
    // ---------------------------------------------------------------

    // Genera un JWT firmado con el secret. Contiene: userId, email y rol.
    // El frontend lo envía en cada request como cookie httpOnly — no es legible por JS.
    public String generarAccessToken(Usuario usuario) {
        // Convertir el secret de String a una clave criptográfica para firmar el JWT
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());

        return Jwts.builder()
                // subject = identificador principal del token (usamos el id del usuario)
                .subject(usuario.getId().toString())
                // claims adicionales: datos que queremos recuperar sin consultar la BD
                .claim("email", usuario.getEmail())
                .claim("rol", usuario.getRol().name())
                // issuedAt = cuándo fue generado
                .issuedAt(new Date())
                // expiration = cuándo expira (ahora + 15 min en ms)
                .expiration(new Date(System.currentTimeMillis() + accessExpirationMs))
                // firmamos con HMAC-SHA256 usando nuestra clave secreta
                .signWith(key)
                .compact(); // genera el String final: header.payload.signature
    }

    // Valida la firma y la expiración del token. Si algo falla, jjwt lanza una excepción.
    // Retorna los Claims (payload) del token para que el caller pueda leer userId, rol, etc.
    public Claims validarAccessToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());

        // parseSignedClaims lanza JwtException si el token es inválido o expiró
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // ---------------------------------------------------------------
    // REFRESH TOKEN — UUID de larga duración (7 días), guardado en BD
    // ---------------------------------------------------------------

    // Genera un UUID aleatorio, lo guarda en la tabla refresh_tokens y lo retorna.
    // A diferencia del access token (que se valida con el secret sin tocar la BD),
    // el refresh token requiere una consulta a la BD para verificar que no fue revocado.
    @Transactional
    public RefreshToken generarRefreshToken(Usuario usuario) {
        RefreshToken refreshToken = new RefreshToken();

        // UUID garantiza unicidad sin necesidad de un contador centralizado
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUsuario(usuario);
        // Fecha de expiración: ahora + días configurados (7 por defecto)
        refreshToken.setExpiraEn(LocalDateTime.now().plusDays(refreshExpirationDays));
        refreshToken.setRevocado(false);

        // Persistimos en BD para poder validarlo y revocarlo después
        return refreshTokenRepository.save(refreshToken);
    }

    // Marca todos los refresh tokens de un usuario como revocados.
    // Se llama en logout y cuando se detecta un uso sospechoso del token.
    @Transactional
    public void revocarRefreshTokensDeUsuario(Long usuarioId) {
        refreshTokenRepository.revocarByUsuarioId(usuarioId);
    }
}
