package com.paperartgifts.backend.audit.controller;

import com.paperartgifts.backend.audit.model.AuditLog;
import com.paperartgifts.backend.audit.service.AuditLogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Auditoría", description = "Historial inmutable de operaciones — solo lectura, solo ADMIN")
@RestController
@RequestMapping("/audit-log")
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    // ?fecha=2026-06-22 — todos los eventos del día
    @GetMapping("/por-fecha")
    public List<AuditLog> porFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return auditLogService.buscarPorFecha(fecha);
    }

    // ?usuarioId=1 — historial de un empleado específico
    @GetMapping("/por-usuario")
    public List<AuditLog> porUsuario(@RequestParam Long usuarioId) {
        return auditLogService.buscarPorUsuario(usuarioId);
    }

    // ?entidad=Producto — todos los cambios a productos
    @GetMapping("/por-entidad")
    public List<AuditLog> porEntidad(@RequestParam String entidad) {
        return auditLogService.buscarPorEntidad(entidad);
    }
}
