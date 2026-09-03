package com.paperartgifts.backend.auth.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne: muchos refresh tokens pueden pertenecer a un mismo usuario
    // (ej: el usuario inició sesión desde el celular y desde la PC)
    // @JoinColumn indica qué columna de esta tabla es la FK hacia usuarios
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // UUID aleatorio generado en Java — único en toda la tabla
    @Column(unique = true, nullable = false)
    private String token;

    // Fecha y hora en que el token deja de ser válido (7 días desde su creación)
    @Column(name = "expira_en", nullable = false)
    private LocalDateTime expiraEn;

    // false = token activo, true = token revocado (logout o reemplazo por refresh)
    // Guardamos el registro en lugar de borrarlo para mantener trazabilidad en auditoría
    @Column(nullable = false)
    private Boolean revocado = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ---------------------------------------------------------------
    // Getters y Setters
    // ---------------------------------------------------------------

    public Long getId() { return id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public LocalDateTime getExpiraEn() { return expiraEn; }
    public void setExpiraEn(LocalDateTime expiraEn) { this.expiraEn = expiraEn; }

    public Boolean getRevocado() { return revocado; }
    public void setRevocado(Boolean revocado) { this.revocado = revocado; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
