package com.paperartgifts.backend.sales.controller;

import com.paperartgifts.backend.audit.annotation.Auditable;
import com.paperartgifts.backend.sales.dto.VentaRequest;
import com.paperartgifts.backend.sales.dto.VentaResponse;
import com.paperartgifts.backend.sales.service.PdfService;
import com.paperartgifts.backend.sales.service.VentaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Ventas", description = "Registro y consulta de ventas")
@RestController
@RequestMapping("/ventas")
public class VentaController {

    private final VentaService ventaService;
    private final PdfService pdfService;

    public VentaController(VentaService ventaService, PdfService pdfService) {
        this.ventaService = ventaService;
        this.pdfService   = pdfService;
    }

    // X-User-Id lo inyecta el Gateway; el controller lo pasa al service para asociar el vendedor
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @Auditable(accion = "CREATE", entidad = "Venta")
    public ResponseEntity<VentaResponse> crear(
            @RequestBody @Valid VentaRequest request,
            @RequestHeader("X-User-Id") Long usuarioId) {
        return ResponseEntity.status(201).body(ventaService.crearVenta(request, usuarioId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public Page<VentaResponse> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // Sort fijo para evitar que Swagger envíe sort=string y rompa la query
        return ventaService.listar(PageRequest.of(page, size, Sort.by("fecha").descending()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public VentaResponse buscarPorId(@PathVariable Long id) {
        return ventaService.buscarPorId(id);
    }

    // Devuelve el PDF como bytes con Content-Type application/pdf
    // El navegador lo descarga automáticamente gracias al header Content-Disposition
    @GetMapping("/{id}/recibo")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<byte[]> descargarRecibo(@PathVariable Long id) {
        byte[] pdf = pdfService.generarRecibo(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=recibo-" + id + ".pdf")
                .body(pdf);
    }
}
