package com.paperartgifts.backend.auth.repository;

import com.paperartgifts.backend.auth.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // Spring Data genera: SELECT * FROM refresh_tokens WHERE token = ?
    // Optional porque el token puede haber sido borrado o nunca haber existido
    Optional<RefreshToken> findByToken(String token);

    // Spring Data genera: DELETE FROM refresh_tokens WHERE usuario_id = ?
    // Usado cuando se elimina un usuario — borra todos sus tokens huérfanos
    void deleteByUsuarioId(Long usuarioId);

    // @Query con JPQL (no SQL) — trabaja con nombres de clases y campos Java, no tablas
    // UPDATE RefreshToken r SET r.revocado = true WHERE r.usuario.id = :usuarioId
    // @Modifying indica que esta query modifica datos (UPDATE/DELETE), no solo los lee
    // clearAutomatically = true limpia el caché de JPA después del UPDATE para evitar
    // que consultas posteriores devuelvan los datos viejos sin ver el cambio
    @Modifying(clearAutomatically = true)
    @Query("UPDATE RefreshToken r SET r.revocado = true WHERE r.usuario.id = :usuarioId")
    void revocarByUsuarioId(@Param("usuarioId") Long usuarioId);
}
