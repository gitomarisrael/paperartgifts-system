package com.paperartgifts.backend.auth.model;

// Enum que representa los tres roles del sistema
// Debe coincidir exactamente con el CHECK de la tabla usuarios:
// CHECK (rol IN ('ADMIN', 'VENDEDOR', 'CLIENTE'))
public enum Rol {
    ADMIN,    // Acceso total: productos, ventas, usuarios, reportes, auditoría
    VENDEDOR, // Puede registrar ventas y consultar productos, no puede administrar usuarios
    CLIENTE   // Solo puede ver su historial de compras (uso futuro)
}
