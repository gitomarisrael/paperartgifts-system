package com.paperartgifts.backend.sales.dao.dto;

import com.paperartgifts.backend.sales.model.Venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Vista resumida de una venta para listados — sin cargar todos los detalles
public class VentaResumenDTO {

    private Long id;
    private LocalDateTime fecha;
    private BigDecimal total;
    private Venta.EstadoVenta estado;
    private String clienteNombre;
    private String vendedorNombre;

    public VentaResumenDTO(Long id, LocalDateTime fecha, BigDecimal total,
                            Venta.EstadoVenta estado, String clienteNombre, String vendedorNombre) {
        this.id = id;
        this.fecha = fecha;
        this.total = total;
        this.estado = estado;
        this.clienteNombre = clienteNombre;
        this.vendedorNombre = vendedorNombre;
    }

    public Long getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public BigDecimal getTotal() { return total; }
    public Venta.EstadoVenta getEstado() { return estado; }
    public String getClienteNombre() { return clienteNombre; }
    public String getVendedorNombre() { return vendedorNombre; }
}
