package com.paperartgifts.backend.products.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    // FK opcional — un producto puede existir sin categoría asignada temporalmente
    // @ManyToOne: muchos productos pueden pertenecer a una misma categoría
    // FetchType.LAZY: Hibernate NO carga la categoría hasta que la uses explícitamente
    // Evita hacer un JOIN innecesario cada vez que consultas un producto
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    // BigDecimal es el tipo correcto para dinero — nunca uses double para precios
    // double tiene errores de redondeo (ej: 0.1 + 0.2 = 0.30000000000000004)
    // NUMERIC(10,2) en PostgreSQL = hasta 10 dígitos con 2 decimales exactos
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private Integer stock = 0;

    // URL de Cloudinary donde vive la imagen — el backend solo guarda la referencia
    @Column(name = "imagen_url", columnDefinition = "TEXT")
    private String imagenUrl;

    // Soft delete: false = inactivo (no aparece en el catálogo), true = activo
    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Se ejecuta justo antes del INSERT — inicializa ambas fechas
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Se ejecuta justo antes de cada UPDATE — mantiene updated_at al día automáticamente
    // Sin esto habría que actualizar el campo manualmente en cada save()
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ---------------------------------------------------------------
    // Getters y Setters
    // ---------------------------------------------------------------

    public Long getId() { return id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
