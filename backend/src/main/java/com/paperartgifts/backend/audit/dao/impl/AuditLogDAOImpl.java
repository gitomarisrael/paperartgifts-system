package com.paperartgifts.backend.audit.dao.impl;

import com.paperartgifts.backend.audit.dao.AuditLogDAO;
import com.paperartgifts.backend.audit.model.AuditLog;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class AuditLogDAOImpl implements AuditLogDAO {

    private final EntityManager em;

    public AuditLogDAOImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public List<AuditLog> buscarPorFecha(LocalDate fecha) {
        return em.createQuery(
                "SELECT a FROM AuditLog a WHERE a.createdAt >= :inicio AND a.createdAt < :fin ORDER BY a.createdAt DESC",
                AuditLog.class)
                .setParameter("inicio", fecha.atStartOfDay())
                .setParameter("fin", fecha.plusDays(1).atStartOfDay())
                .getResultList();
    }

    @Override
    public List<AuditLog> buscarPorUsuario(Long usuarioId) {
        return em.createQuery(
                "SELECT a FROM AuditLog a WHERE a.usuarioId = :uid ORDER BY a.createdAt DESC",
                AuditLog.class)
                .setParameter("uid", usuarioId)
                .getResultList();
    }

    @Override
    public List<AuditLog> buscarPorEntidad(String entidad) {
        return em.createQuery(
                "SELECT a FROM AuditLog a WHERE a.entidad = :entidad ORDER BY a.createdAt DESC",
                AuditLog.class)
                .setParameter("entidad", entidad)
                .getResultList();
    }
}
