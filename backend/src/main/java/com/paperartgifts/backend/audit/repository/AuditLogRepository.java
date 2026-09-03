package com.paperartgifts.backend.audit.repository;

import com.paperartgifts.backend.audit.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

// Solo save() y findAll() — la auditoría es inmutable, nunca se borra
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {}
