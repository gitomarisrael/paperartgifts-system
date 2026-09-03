package com.paperartgifts.backend.sales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class VentaRequest {

    // Cliente opcional — venta anónima presencial no requiere clienteId
    private Long clienteId;

    // @Valid propaga la validación a cada DetalleVentaRequest de la lista
    @NotEmpty(message = "La venta debe tener al menos un producto")
    @Valid
    private List<DetalleVentaRequest> detalles;

    private String notas;

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

    public List<DetalleVentaRequest> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVentaRequest> detalles) { this.detalles = detalles; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}
