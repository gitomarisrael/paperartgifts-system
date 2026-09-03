package com.paperartgifts.backend.audit.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Marca un método de controller para que AuditAspect registre automáticamente la operación
// Uso: @Auditable(accion = "CREATE", entidad = "Producto")
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Auditable {
    String accion();   // CREATE | UPDATE | DELETE
    String entidad();  // Producto | Venta | Cliente | Categoria
}
