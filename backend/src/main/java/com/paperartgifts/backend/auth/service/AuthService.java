package com.paperartgifts.backend.auth.service;

import com.paperartgifts.backend.auth.dto.AuthResponse;
import com.paperartgifts.backend.auth.dto.LoginRequest;
import com.paperartgifts.backend.auth.model.RefreshToken;
import com.paperartgifts.backend.auth.model.Usuario;
import com.paperartgifts.backend.auth.repository.RefreshTokenRepository;
import com.paperartgifts.backend.auth.repository.UsuarioRepository;
import com.paperartgifts.backend.shared.logging.AppLogger;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       TokenService tokenService,
                       PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------------------------------------------------------------
    // LOGIN
    // ---------------------------------------------------------------
    @Transactional
    public LoginResult login(LoginRequest request) {

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    AppLogger.fail(log, AppLogger.AUTH, AppLogger.LOGIN,
                            "email no encontrado | email={}", request.getEmail());
                    return new EntityNotFoundException("Credenciales inválidas");
                });

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPasswordHash())) {
            AppLogger.fail(log, AppLogger.AUTH, AppLogger.LOGIN,
                    "contraseña incorrecta | email={}", request.getEmail());
            throw new EntityNotFoundException("Credenciales inválidas");
        }

        if (!usuario.getActivo()) {
            AppLogger.fail(log, AppLogger.AUTH, AppLogger.LOGIN,
                    "usuario inactivo | email={}", request.getEmail());
            throw new EntityNotFoundException("Credenciales inválidas");
        }

        String accessToken = tokenService.generarAccessToken(usuario);
        RefreshToken refreshToken = tokenService.generarRefreshToken(usuario);

        AppLogger.ok(log, AppLogger.AUTH, AppLogger.LOGIN,
                "usuario autenticado | email={} rol={}", request.getEmail(), usuario.getRol());

        AuthResponse authResponse = new AuthResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol().name()
        );

        return new LoginResult(accessToken, refreshToken.getToken(), authResponse);
    }

    // ---------------------------------------------------------------
    // REFRESH
    // ---------------------------------------------------------------
    public String refresh(String refreshTokenStr) {

        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> {
                    AppLogger.fail(log, AppLogger.AUTH, AppLogger.REFRESH,
                            "refresh token no encontrado");
                    return new EntityNotFoundException("Refresh token inválido");
                });

        if (refreshToken.getRevocado()) {
            AppLogger.fail(log, AppLogger.AUTH, AppLogger.REFRESH,
                    "refresh token revocado | usuarioId={}", refreshToken.getUsuario().getId());
            throw new EntityNotFoundException("Refresh token revocado");
        }

        if (refreshToken.getExpiraEn().isBefore(LocalDateTime.now())) {
            AppLogger.fail(log, AppLogger.AUTH, AppLogger.REFRESH,
                    "refresh token expirado | usuarioId={}", refreshToken.getUsuario().getId());
            throw new EntityNotFoundException("Refresh token expirado");
        }

        AppLogger.ok(log, AppLogger.AUTH, AppLogger.REFRESH,
                "access token renovado | usuarioId={}", refreshToken.getUsuario().getId());

        return tokenService.generarAccessToken(refreshToken.getUsuario());
    }

    // ---------------------------------------------------------------
    // LOGOUT
    // ---------------------------------------------------------------
    @Transactional
    public void logout(String refreshTokenStr) {
        refreshTokenRepository.findByToken(refreshTokenStr).ifPresent(rt -> {
            rt.setRevocado(true);
            refreshTokenRepository.save(rt);
            AppLogger.ok(log, AppLogger.AUTH, AppLogger.LOGOUT,
                    "sesión cerrada | usuarioId={}", rt.getUsuario().getId());
        });
    }

    public record LoginResult(String accessToken, String refreshToken, AuthResponse authResponse) {}
}
