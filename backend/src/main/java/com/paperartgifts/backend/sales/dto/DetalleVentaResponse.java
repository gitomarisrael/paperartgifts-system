package com.paperartgifts.backend.sales.dto;

import com.paperartgifts.backend.sales.model.DetalleVenta;

import java.math.BigDecimal;

public class DetalleVentaResponse {

    private Long productoId;
    private String productoNombre;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;

    public static DetalleVentaResponse from(DetalleVenta d) {
        DetalleVentaResponse r = new DetalleVentaResponse();
        r.productoId      = d.getProducto().getId();
        r.productoNombre  = d.getProducto().getNombre();
        r.cantidad        = d.getCantidad();
        r.precioUnitario  = d.getPrecioUnitario();
        r.subtotal        = d.getSubtotal();
        return r;
    }

    public Long getProductoId() { return productoId; }
    public String getProductoNombre() { return productoNombre; }
    public Integer getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getSubtotal() { return subtotal; }
}
