package com.paperartgifts.backend.audit.dao;

import com.paperartgifts.backend.audit.model.AuditLog;

import java.time.LocalDate;
import java.util.List;

public interface AuditLogDAO {

    // Todos los eventos de un día específico — para revisión diaria
    List<AuditLog> buscarPorFecha(LocalDate fecha);

    // Historial de acciones de un usuario — para auditar a un empleado
    List<AuditLog> buscarPorUsuario(Long usuarioId);

    // Historial de cambios sobre una entidad — ej: todos los cambios a "Producto"
    List<AuditLog> buscarPorEntidad(String entidad);
}
