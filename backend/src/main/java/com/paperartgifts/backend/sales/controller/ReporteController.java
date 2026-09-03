package com.paperartgifts.backend.sales.controller;

import com.paperartgifts.backend.sales.dao.dto.ProductoMasVendidoDTO;
import com.paperartgifts.backend.sales.dao.dto.ReporteDiarioDTO;
import com.paperartgifts.backend.sales.dao.dto.VentaResumenDTO;
import com.paperartgifts.backend.sales.service.VentaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Reportes", description = "Reportes de ventas y estadísticas")
@RestController
@RequestMapping("/reportes")
@PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
public class ReporteController {

    private final VentaService ventaService;

    public ReporteController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    // Totales del día actual para el dashboard — se recalcula en cada consulta
    @GetMapping("/diario")
    public ReporteDiarioDTO reporteDiario() {
        return ventaService.reporteDiario();
    }

    // ?limit=10 para obtener el top N de productos más vendidos
    @GetMapping("/productos-mas-vendidos")
    public List<ProductoMasVendidoDTO> productosMasVendidos(
            @RequestParam(defaultValue = "10") int limit) {
        return ventaService.productosMasVendidos(limit);
    }

    // ?inicio=2026-01-01&fin=2026-06-30 — formato ISO 8601
    @GetMapping("/ventas-por-periodo")
    public List<VentaResumenDTO> ventasPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ventaService.ventasPorPeriodo(inicio, fin);
    }
}
