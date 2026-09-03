package com.paperartgifts.backend.audit.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nullable — algunas acciones las ejecuta el sistema sin usuario (tareas automáticas)
    @Column(name = "usuario_id")
    private Long usuarioId;

    // Verbo de la acción: CREATE, UPDATE, DELETE, LOGIN, LOGOUT
    @Column(nullable = false, length = 50)
    private String accion;

    // Nombre de la entidad afectada: Producto, Venta, Cliente, etc.
    @Column(nullable = false, length = 50)
    private String entidad;

    @Column(name = "entidad_id")
    private Long entidadId;

    // Texto libre con contexto adicional: nombre del producto, total de la venta, etc.
    @Column(columnDefinition = "TEXT")
    private String detalle;

    @Column(length = 45)
    private String ip;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ---------------------------------------------------------------
    // Getters
    // ---------------------------------------------------------------

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public String getAccion() { return accion; }
    public String getEntidad() { return entidad; }
    public Long getEntidadId() { return entidadId; }
    public String getDetalle() { return detalle; }
    public String getIp() { return ip; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // ---------------------------------------------------------------
    // Setters
    // ---------------------------------------------------------------

    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public void setAccion(String accion) { this.accion = accion; }
    public void setEntidad(String entidad) { this.entidad = entidad; }
    public void setEntidadId(Long entidadId) { this.entidadId = entidadId; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public void setIp(String ip) { this.ip = ip; }
}
