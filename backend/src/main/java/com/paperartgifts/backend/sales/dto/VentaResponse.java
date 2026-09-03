package com.paperartgifts.backend.sales.dto;

import com.paperartgifts.backend.sales.model.Venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VentaResponse {

    private Long id;
    private LocalDateTime fecha;
    private BigDecimal total;
    private String estado;
    private String notas;
    private Long clienteId;
    private String clienteNombre;
    private Long vendedorId;
    private String vendedorNombre;
    private List<DetalleVentaResponse> detalles;

    public static VentaResponse from(Venta v) {
        VentaResponse r = new VentaResponse();
        r.id           = v.getId();
        r.fecha        = v.getFecha();
        r.total        = v.getTotal();
        r.estado       = v.getEstado().name();
        r.notas        = v.getNotas();
        r.vendedorId    = v.getUsuario().getId();
        r.vendedorNombre = v.getUsuario().getNombre();

        if (v.getCliente() != null) {
            r.clienteId     = v.getCliente().getId();
            r.clienteNombre = v.getCliente().getNombre();
        }

        r.detalles = v.getDetalles().stream()
                .map(DetalleVentaResponse::from)
                .toList();
        return r;
    }

    public Long getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public BigDecimal getTotal() { return total; }
    public String getEstado() { return estado; }
    public String getNotas() { return notas; }
    public Long getClienteId() { return clienteId; }
    public String getClienteNombre() { return clienteNombre; }
    public Long getVendedorId() { return vendedorId; }
    public String getVendedorNombre() { return vendedorNombre; }
    public List<DetalleVentaResponse> getDetalles() { return detalles; }
}
