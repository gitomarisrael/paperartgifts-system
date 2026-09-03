package com.paperartgifts.backend.sales.dto;

import com.paperartgifts.backend.sales.model.Cliente;
import jakarta.validation.constraints.NotBlank;

public class ClienteRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String email;
    private String telefono;
    private Cliente.TipoCliente tipoCliente = Cliente.TipoCliente.PRESENCIAL;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public Cliente.TipoCliente getTipoCliente() { return tipoCliente; }
    public void setTipoCliente(Cliente.TipoCliente tipoCliente) { this.tipoCliente = tipoCliente; }
}
