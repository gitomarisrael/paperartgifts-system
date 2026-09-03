package com.paperartgifts.backend.sales.dao;

import com.paperartgifts.backend.sales.dao.dto.ProductoMasVendidoDTO;
import com.paperartgifts.backend.sales.dao.dto.ReporteDiarioDTO;
import com.paperartgifts.backend.sales.dao.dto.VentaResumenDTO;

import java.time.LocalDate;
import java.util.List;

public interface VentaDAO {

    // Totales y cantidad de ventas del día actual para el dashboard
    ReporteDiarioDTO obtenerReporteDiario();

    // Ranking de productos más vendidos — útil para decisiones de restock
    List<ProductoMasVendidoDTO> obtenerProductosMasVendidos(int limit);

    // Ventas en un rango de fechas con datos básicos — para reportes históricos
    List<VentaResumenDTO> obtenerVentasPorPeriodo(LocalDate inicio, LocalDate fin);
}
