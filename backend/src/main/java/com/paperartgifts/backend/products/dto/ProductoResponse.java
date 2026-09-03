package com.paperartgifts.backend.products.dto;

import com.paperartgifts.backend.products.model.Producto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Lo que el backend devuelve al frontend cuando consulta un producto.
// Incluye categoriaNombre para que el frontend no tenga que hacer una segunda llamada.
public class ProductoResponse {

    private Long id;
    private String nombre;
    private Long categoriaId;
    private String categoriaNombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;
    private String imagenUrl;
    private Boolean activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor estático que convierte una entidad Producto en este DTO.
    // Centralizar la conversión aquí evita repetir la lógica en cada controller o service.
    public static ProductoResponse from(Producto producto) {
        ProductoResponse r = new ProductoResponse();
        r.id           = producto.getId();
        r.nombre       = producto.getNombre();
        r.descripcion  = producto.getDescripcion();
        r.precio       = producto.getPrecio();
        r.stock        = producto.getStock();
        r.imagenUrl    = producto.getImagenUrl();
        r.activo       = producto.getActivo();
        r.createdAt    = producto.getCreatedAt();
        r.updatedAt    = producto.getUpdatedAt();

        // La categoría puede ser null si el producto no tiene categoría asignada
        if (producto.getCategoria() != null) {
            r.categoriaId     = producto.getCategoria().getId();
            r.categoriaNombre = producto.getCategoria().getNombre();
        }
        return r;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Long getCategoriaId() { return categoriaId; }
    public String getCategoriaNombre() { return categoriaNombre; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public Integer getStock() { return stock; }
    public String getImagenUrl() { return imagenUrl; }
    public Boolean getActivo() { return activo; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
