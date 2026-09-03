package com.paperartgifts.backend.sales.dto;

import com.paperartgifts.backend.sales.model.Cliente;

import java.time.LocalDateTime;

public class ClienteResponse {

    private Long id;
    private String nombre;
    private String email;
    private String telefono;
    private String tipoCliente;
    private LocalDateTime createdAt;

    public static ClienteResponse from(Cliente c) {
        ClienteResponse r = new ClienteResponse();
        r.id          = c.getId();
        r.nombre      = c.getNombre();
        r.email       = c.getEmail();
        r.telefono    = c.getTelefono();
        r.tipoCliente = c.getTipoCliente().name();
        r.createdAt   = c.getCreatedAt();
        return r;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getTipoCliente() { return tipoCliente; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
