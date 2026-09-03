package com.paperartgifts.backend.sales.dao.dto;

import java.math.BigDecimal;

// Ranking de productos — GROUP BY producto_id ORDER BY SUM(cantidad) DESC
public class ProductoMasVendidoDTO {

    private Long productoId;
    private String nombre;
    private Long cantidadVendida;
    private BigDecimal totalGenerado;

    public ProductoMasVendidoDTO(Long productoId, String nombre,
                                  Long cantidadVendida, BigDecimal totalGenerado) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.cantidadVendida = cantidadVendida;
        this.totalGenerado = totalGenerado;
    }

    public Long getProductoId() { return productoId; }
    public String getNombre() { return nombre; }
    public Long getCantidadVendida() { return cantidadVendida; }
    public BigDecimal getTotalGenerado() { return totalGenerado; }
}
