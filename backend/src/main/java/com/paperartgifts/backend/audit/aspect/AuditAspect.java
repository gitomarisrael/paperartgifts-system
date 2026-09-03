package com.paperartgifts.backend.audit.aspect;

import com.paperartgifts.backend.audit.annotation.Auditable;
import com.paperartgifts.backend.audit.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Aspect
@Component
public class AuditAspect {

    private final AuditLogService auditLogService;

    public AuditAspect(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    // @AfterReturning solo se ejecuta si el método termina SIN excepción
    // Así no auditamos operaciones fallidas como si hubieran tenido éxito
    @AfterReturning(
        pointcut = "@annotation(auditable)",
        returning = "resultado"
    )
    public void registrar(JoinPoint joinPoint, Auditable auditable, Object resultado) {

        Long usuarioId = extraerUsuarioId();
        Long entidadId = extraerEntidadId(resultado);
        String ip      = extraerIp();
        String detalle = construirDetalle(joinPoint, entidadId);

        auditLogService.registrar(usuarioId, auditable.accion(),
                auditable.entidad(), entidadId, detalle, ip);
    }

    // ---------------------------------------------------------------
    // Helpers privados
    // ---------------------------------------------------------------

    // El GatewayHeadersFilter guarda el userId como principal del SecurityContext
    private Long extraerUsuarioId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) return null;
        try {
            return Long.parseLong(auth.getPrincipal().toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Intenta obtener el ID del objeto devuelto llamando a getId() por reflexión.
    // Funciona con ProductoResponse, VentaResponse, ClienteResponse — todos tienen getId().
    // Si la respuesta viene envuelta en ResponseEntity, extrae el body primero.
    private Long extraerEntidadId(Object resultado) {
        if (resultado == null) return null;

        Object body = resultado;
        if (resultado instanceof ResponseEntity<?> re) {
            body = re.getBody();
        }
        if (body == null) return null;

        try {
            Method getId = body.getClass().getMethod("getId");
            Object id = getId.invoke(body);
            if (id instanceof Long l) return l;
            if (id instanceof Integer i) return i.longValue();
        } catch (Exception ignored) {}

        return null;
    }

    // Obtiene la IP real del request actual — usa X-Forwarded-For si viene de un proxy/Gateway
    private String extraerIp() {
        try {
            ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return null;
            HttpServletRequest request = attrs.getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            return (forwarded != null) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
        } catch (Exception e) {
            return null;
        }
    }

    // Construye un texto legible para el campo `detalle` de audit_log
    private String construirDetalle(JoinPoint joinPoint, Long entidadId) {
        return joinPoint.getSignature().getName() + " → id=" + entidadId;
    }
}
