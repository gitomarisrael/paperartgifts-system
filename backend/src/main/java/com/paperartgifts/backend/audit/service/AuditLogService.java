package com.paperartgifts.backend.audit.service;

import com.paperartgifts.backend.audit.dao.AuditLogDAO;
import com.paperartgifts.backend.audit.model.AuditLog;
import com.paperartgifts.backend.audit.repository.AuditLogRepository;
import com.paperartgifts.backend.shared.logging.AppLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;
    private final AuditLogDAO auditLogDAO;

    public AuditLogService(AuditLogRepository auditLogRepository, AuditLogDAO auditLogDAO) {
        this.auditLogRepository = auditLogRepository;
        this.auditLogDAO        = auditLogDAO;
    }

    // REQUIRES_NEW garantiza que el audit se guarda aunque la transacción principal haga rollback
    // Ej: si la venta falla a mitad, igual queremos saber que alguien intentó crearla
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(Long usuarioId, String accion, String entidad,
                          Long entidadId, String detalle, String ip) {
        AuditLog entry = new AuditLog();
        entry.setUsuarioId(usuarioId);
        entry.setAccion(accion);
        entry.setEntidad(entidad);
        entry.setEntidadId(entidadId);
        entry.setDetalle(detalle);
        entry.setIp(ip);

        auditLogRepository.save(entry);

        AppLogger.debug(log, AppLogger.AUDITORIA, accion,
                "registrado | entidad={} id={} usuario={}", entidad, entidadId, usuarioId);
    }

    // ---------------------------------------------------------------
    // CONSULTAS (solo ADMIN via AuditLogController)
    // ---------------------------------------------------------------

    public List<AuditLog> buscarPorFecha(LocalDate fecha) {
        return auditLogDAO.buscarPorFecha(fecha);
    }

    public List<AuditLog> buscarPorUsuario(Long usuarioId) {
        return auditLogDAO.buscarPorUsuario(usuarioId);
    }

    public List<AuditLog> buscarPorEntidad(String entidad) {
        return auditLogDAO.buscarPorEntidad(entidad);
    }
}
