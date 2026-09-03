package com.paperartgifts.backend.auth.dto;

// Lo que el backend devuelve en el body después de un login exitoso.
// Las cookies (access_token y refresh_token) se setean en los headers — no van aquí.
// Este body solo sirve para que el frontend sepa quién es el usuario sin llamar a /auth/me
public class AuthResponse {

    private Long id;
    private String nombre;
    private String email;
    private String rol;

    public AuthResponse(Long id, String nombre, String email, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getRol() { return rol; }
}
