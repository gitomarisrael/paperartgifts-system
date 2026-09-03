package com.paperartgifts.backend.products.controller;

import com.paperartgifts.backend.audit.annotation.Auditable;
import com.paperartgifts.backend.products.dto.ProductoRequest;
import com.paperartgifts.backend.products.dto.ProductoResponse;
import com.paperartgifts.backend.products.service.ProductoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Productos", description = "Catálogo, inventario y gestión de productos")
@RestController
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // ---------------------------------------------------------------
    // GET /productos
    // ---------------------------------------------------------------
    // Catálogo paginado con filtros opcionales por URL:
    // /productos?categoriaId=1&precioMin=10&precioMax=100&page=0&size=12
    // Todos los parámetros son opcionales — si no vienen, no se filtran
    // Pageable lo resuelve Spring automáticamente desde los params ?page=&size=&sort=
    @GetMapping
    public Page<ProductoResponse> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return productoService.listar(categoriaId, precioMin, precioMax,
                PageRequest.of(page, size, Sort.by("nombre").ascending()));
    }

    // ---------------------------------------------------------------
    // GET /productos/search?q=cuaderno
    // ---------------------------------------------------------------
    // Búsqueda por nombre — debe ir ANTES de /{id} para que Spring no confunda
    // "search" con un id numérico
    @GetMapping("/search")
    public Page<ProductoResponse> buscar(
            @RequestParam String q,
            Pageable pageable) {
        return productoService.buscarPorNombre(q, pageable);
    }

    // ---------------------------------------------------------------
    // GET /productos/stock-bajo?umbral=5
    // ---------------------------------------------------------------
    // Lista productos con stock por debajo del umbral — para alertas del dashboard
    @GetMapping("/stock-bajo")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public List<ProductoResponse> stockBajo(
            @RequestParam(defaultValue = "5") int umbral) {
        return productoService.listarConStockBajo(umbral);
    }

    // ---------------------------------------------------------------
    // GET /productos/{id}
    // ---------------------------------------------------------------
    @GetMapping("/{id}")
    public ProductoResponse buscarPorId(@PathVariable Long id) {
        return productoService.buscarPorId(id);
    }

    // ---------------------------------------------------------------
    // POST /productos
    // ---------------------------------------------------------------
    // Recibe los campos del producto como form fields + imagen como archivo.
    // @ModelAttribute enlaza cada campo del form con las propiedades del DTO.
    // Swagger lo muestra como campos individuales (compatible con FormData en React).
    @PostMapping(consumes = "multipart/form-data")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditable(accion = "CREATE", entidad = "Producto")
    public ResponseEntity<ProductoResponse> crear(
            @ParameterObject @Valid @ModelAttribute ProductoRequest request,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen)
            throws IOException {
        return ResponseEntity.status(201).body(productoService.crear(request, imagen));
    }

    // ---------------------------------------------------------------
    // PUT /productos/{id}
    // ---------------------------------------------------------------
    // Edición completa del producto. La imagen es opcional — si no viene, mantiene la actual.
    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditable(accion = "UPDATE", entidad = "Producto")
    public ProductoResponse editar(
            @PathVariable Long id,
            @ParameterObject @Valid @ModelAttribute ProductoRequest request,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen)
            throws IOException {
        return productoService.editar(id, request, imagen);
    }

    // ---------------------------------------------------------------
    // PATCH /productos/{id}/stock
    // ---------------------------------------------------------------
    // Ajuste parcial de stock sin necesidad de enviar todos los datos del producto.
    // cantidad positiva = entrada de mercancía, negativa = salida/corrección
    // ADMIN y VENDEDOR pueden ajustar stock
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ProductoResponse ajustarStock(
            @PathVariable Long id,
            @RequestParam int cantidad) {
        return productoService.ajustarStock(id, cantidad);
    }

    // ---------------------------------------------------------------
    // DELETE /productos/{id}
    // ---------------------------------------------------------------
    // Soft delete — marca el producto como inactivo sin borrarlo de la BD.
    // 204 No Content es la respuesta estándar para DELETE exitoso sin cuerpo.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditable(accion = "DELETE", entidad = "Producto")
    public ResponseEntity<Void> darDeBaja(@PathVariable Long id) {
        productoService.darDeBaja(id);
        return ResponseEntity.noContent().build();
    }
}
