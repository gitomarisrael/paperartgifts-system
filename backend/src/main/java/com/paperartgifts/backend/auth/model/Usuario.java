package com.paperartgifts.backend.auth.model;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

// @Entity le dice a JPA/Hibernate que esta clase representa una tabla en la BD
// @Table(name = "usuarios") mapea explícitamente al nombre exacto de la tabla
@Entity
@Table(name = "usuarios")
public class Usuario implements UserDetails {

    // BIGSERIAL en PostgreSQL = Long en Java + GenerationType.IDENTITY
    // IDENTITY significa que la BD genera el ID automáticamente al insertar
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column(nullable = false) refleja el NOT NULL del SQL
    @Column(nullable = false, length = 100)
    private String nombre;

    // unique = true refleja el UNIQUE NOT NULL del SQL
    // Hibernate lanzará una excepción si intentas insertar un email duplicado
    @Column(unique = true, nullable = false, length = 150)
    private String email;

    // Guardamos el nombre de la columna exacto porque tiene guión bajo
    // En Java usamos camelCase (passwordHash), en BD está como password_hash
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // @Enumerated(EnumType.STRING) guarda "ADMIN", "VENDEDOR" o "CLIENTE" en texto
    // Si usáramos EnumType.ORDINAL guardaría 0, 1, 2 — peligroso si reordenamos el enum
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    // Soft delete: en lugar de borrar el usuario, lo marcamos como inactivo
    @Column(nullable = false)
    private Boolean activo = true;

    // updatable = false: Hibernate nunca sobreescribe este campo después del INSERT inicial
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Asigna la fecha actual justo antes del primer INSERT en la BD
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ---------------------------------------------------------------
    // Implementación de UserDetails — interfaz de Spring Security
    // ---------------------------------------------------------------
    // Spring Security usa esta interfaz para manejar la autenticación.
    // Al implementarla, le decimos a Spring cómo obtener el rol y la
    // contraseña del usuario sin conocer nuestra estructura interna.

    // Convierte el rol en una lista de permisos que Spring Security entiende
    // El prefijo "ROLE_" es obligatorio para que @PreAuthorize("hasRole('ADMIN')") funcione
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    // Spring Security llama getPassword() para comparar con el hash almacenado
    // Nuestro campo se llama passwordHash, pero la interfaz exige getPassword()
    @Override
    public String getPassword() {
        return passwordHash;
    }

    // Spring Security usa getUsername() como identificador único del usuario
    // Usamos el email porque es único en nuestra tabla (no el nombre)
    @Override
    public String getUsername() {
        return email;
    }

    // Los tres métodos siguientes controlan el estado de la cuenta
    // Usamos el campo "activo" para deshabilitar usuarios sin borrarlos
    @Override
    public boolean isAccountNonExpired() {
        return activo;
    }

    @Override
    public boolean isAccountNonLocked() {
        return activo;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }

    // ---------------------------------------------------------------
    // Getters y Setters
    // ---------------------------------------------------------------

    public Long getId() { return id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
