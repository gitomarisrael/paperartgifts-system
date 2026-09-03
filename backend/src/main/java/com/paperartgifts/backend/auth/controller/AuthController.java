package com.paperartgifts.backend.auth.controller;

import com.paperartgifts.backend.auth.dto.AuthResponse;
import com.paperartgifts.backend.auth.dto.LoginRequest;
import com.paperartgifts.backend.auth.model.Usuario;
import com.paperartgifts.backend.auth.repository.UsuarioRepository;
import com.paperartgifts.backend.auth.service.AuthService;
import com.paperartgifts.backend.auth.service.LoginRateLimiter;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;


@Tag(name = "Auth", description = "Login, logout y refresh de sesión")
@RestController
@RequestMapping("/auth")
public class AuthController {

    // En dev (HTTP) las cookies no pueden ser Secure — el browser las rechazaría
    // En prod (HTTPS) deben ser Secure para evitar que viajen en texto plano
    // Se controla desde application.properties con app.cookie.secure=true/false
    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    private static final long ACCESS_TOKEN_MAX_AGE  = 900;    // 15 minutos en segundos
    private static final long REFRESH_TOKEN_MAX_AGE = 604800; // 7 días en segundos

    private final AuthService authService;
    private final UsuarioRepository usuarioRepository;
    private final LoginRateLimiter rateLimiter;

    public AuthController(AuthService authService,
                          UsuarioRepository usuarioRepository,
                          LoginRateLimiter rateLimiter) {
        this.authService = authService;
        this.usuarioRepository = usuarioRepository;
        this.rateLimiter = rateLimiter;
    }

    // ---------------------------------------------------------------
    // POST /auth/login
    // ---------------------------------------------------------------
    // Recibe email + password, verifica credenciales y setea ambas cookies.
    // Las cookies son httpOnly → JavaScript del frontend NO puede leerlas,
    // lo que protege contra ataques XSS que intenten robar el token.
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request,
                                              HttpServletRequest httpRequest) {

        // Obtener la IP del cliente — si viene detrás de un proxy/Gateway usa X-Forwarded-For
        String ip = httpRequest.getHeader("X-Forwarded-For");
        if (ip == null) ip = httpRequest.getRemoteAddr();

        // Verificar que esta IP no haya superado los 5 intentos en los últimos 15 minutos
        if (!rateLimiter.intentoPermitido(ip)) {
            // 429 Too Many Requests — el cliente debe esperar antes de reintentar
            return ResponseEntity.status(429).build();
        }

        AuthService.LoginResult result = authService.login(request);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        buildCookie("access_token", result.accessToken(), ACCESS_TOKEN_MAX_AGE).toString())
                .header(HttpHeaders.SET_COOKIE,
                        buildCookie("refresh_token", result.refreshToken(), REFRESH_TOKEN_MAX_AGE).toString())
                .body(result.authResponse());
    }

    // ---------------------------------------------------------------
    // POST /auth/refresh
    // ---------------------------------------------------------------
    // El browser envía la cookie refresh_token automáticamente.
    // @CookieValue extrae su valor del header Cookie de la request.
    // Si la cookie no existe, Spring lanza MissingRequestCookieException → 400.
    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(
            @CookieValue(name = "refresh_token", required = false) String refreshToken) {

        if (refreshToken == null) {
            return ResponseEntity.status(401).build();
        }

        String nuevoAccessToken = authService.refresh(refreshToken);

        // Solo renovamos la cookie del access token — el refresh token sigue igual
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        buildCookie("access_token", nuevoAccessToken, ACCESS_TOKEN_MAX_AGE).toString())
                .build();
    }

    // ---------------------------------------------------------------
    // POST /auth/logout
    // ---------------------------------------------------------------
    // Revoca el refresh token en BD y borra ambas cookies del browser.
    // Borrar una cookie = reenviarla con Max-Age=0 y value vacío
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = "refresh_token", required = false) String refreshToken) {

        if (refreshToken != null) {
            authService.logout(refreshToken);
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, buildCookie("access_token", "", 0).toString())
                .header(HttpHeaders.SET_COOKIE, buildCookie("refresh_token", "", 0).toString())
                .build();
    }

    // ---------------------------------------------------------------
    // GET /auth/me
    // ---------------------------------------------------------------
    // El Gateway pone X-User-Id en el header después de validar el JWT.
    // GatewayHeadersFilter ya lo procesó — aquí solo lo usamos para buscar al usuario en BD.
    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        if (userId == null) {
            return ResponseEntity.status(401).build();
        }

        Usuario usuario = usuarioRepository.findById(Long.parseLong(userId))
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        return ResponseEntity.ok(new AuthResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol().name()
        ));
    }

    // ---------------------------------------------------------------
    // Helper — construye una cookie httpOnly con los atributos de seguridad
    // ---------------------------------------------------------------
    // Centralizado aquí para no repetir la configuración en cada endpoint.
    // SameSite=Strict impide que la cookie se envíe en requests cross-site
    // (protege contra ataques CSRF — el navegador solo la manda al mismo dominio)
    private ResponseCookie buildCookie(String name, String value, long maxAgeSeconds) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)              // invisible para JavaScript
                .secure(cookieSecure)        // true en prod (HTTPS), false en dev (HTTP)
                .sameSite("Strict")          // no se envía en requests cross-site
                .path("/")                   // válida para todas las rutas
                .maxAge(maxAgeSeconds)       // 0 = borrar la cookie del browser
                .build();
    }
}
