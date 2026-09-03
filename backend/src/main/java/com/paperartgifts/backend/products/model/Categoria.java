package com.paperartgifts.backend.products.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // UNIQUE NOT NULL en la tabla — no puede haber dos categorías con el mismo nombre
    @Column(unique = true, nullable = false, length = 80)
    private String nombre;

    // TEXT en PostgreSQL = sin límite de longitud, campo opcional
    @Column(columnDefinition = "TEXT")
    private String descripcion;

    // ---------------------------------------------------------------
    // Getters y Setters
    // ---------------------------------------------------------------

    public Long getId() { return id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
