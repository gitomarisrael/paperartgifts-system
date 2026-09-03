package com.paperartgifts.backend.sales.dao.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// Resumen del día actual: cuánto se vendió y cuántas transacciones hubo
public class ReporteDiarioDTO {

    private LocalDate fecha;
    private Long cantidadVentas;
    private BigDecimal totalVentas;
    private BigDecimal ventaPromedio;

    public ReporteDiarioDTO(LocalDate fecha, Long cantidadVentas,
                             BigDecimal totalVentas, BigDecimal ventaPromedio) {
        this.fecha = fecha;
        this.cantidadVentas = cantidadVentas;
        this.totalVentas = totalVentas;
        this.ventaPromedio = ventaPromedio;
    }

    public LocalDate getFecha() { return fecha; }
    public Long getCantidadVentas() { return cantidadVentas; }
    public BigDecimal getTotalVentas() { return totalVentas; }
    public BigDecimal getVentaPromedio() { return ventaPromedio; }
}
