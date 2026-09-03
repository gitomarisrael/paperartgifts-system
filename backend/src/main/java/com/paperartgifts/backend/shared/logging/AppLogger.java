package com.paperartgifts.backend.shared.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Nomenclatura de logs homologada para PaperArtGifts.
 *
 * Formato: [MÓDULO][OPERACIÓN][RESULTADO] descripción | campo=valor campo=valor
 *
 * Módulos:   AUTH | PRODUCTOS | CATEGORIAS | VENTAS | CLIENTES | AUDITORIA
 * Operación: LOGIN | LOGOUT | CREATE | UPDATE | DELETE | LIST | DETAIL | STOCK
 * Resultado: OK | FAIL | ERROR
 *
 * Ejemplos:
 *   [AUTH][LOGIN][OK] usuario autenticado | email=admin@paperart.local rol=ADMIN
 *   [AUTH][LOGIN][FAIL] credenciales inválidas | email=desconocido@test.com
 *   [PRODUCTOS][CREATE][OK] producto creado | id=1 nombre=Cuaderno A5
 *   [PRODUCTOS][DELETE][OK] producto dado de baja | id=1
 *   [CATEGORIAS][CREATE][ERROR] constraint violado | nombre=Papelería
 *   [VENTAS][CREATE][OK] venta registrada | id=5 total=125.00 items=3
 *
 * Cómo buscar en logs:
 *   grep "[ERROR]"           → todos los errores
 *   grep "[AUTH]"            → solo operaciones de autenticación
 *   grep "[PRODUCTOS][CREATE][OK]" → creaciones exitosas de productos
 */
public class AppLogger {

    // ---------------------------------------------------------------
    // Módulos disponibles
    // ---------------------------------------------------------------
    public static final String AUTH       = "AUTH";
    public static final String PRODUCTOS  = "PRODUCTOS";
    public static final String CATEGORIAS = "CATEGORIAS";
    public static final String VENTAS     = "VENTAS";
    public static final String CLIENTES   = "CLIENTES";
    public static final String AUDITORIA  = "AUDITORIA";

    // ---------------------------------------------------------------
    // Operaciones disponibles
    // ---------------------------------------------------------------
    public static final String LOGIN    = "LOGIN";
    public static final String LOGOUT   = "LOGOUT";
    public static final String CREATE   = "CREATE";
    public static final String UPDATE   = "UPDATE";
    public static final String DELETE   = "DELETE";
    public static final String LIST     = "LIST";
    public static final String DETAIL   = "DETAIL";
    public static final String STOCK    = "STOCK";
    public static final String REFRESH  = "REFRESH";

    // ---------------------------------------------------------------
    // Resultados disponibles
    // ---------------------------------------------------------------
    public static final String OK    = "OK";
    public static final String FAIL  = "FAIL";
    public static final String ERROR = "ERROR";

    // ---------------------------------------------------------------
    // API pública: métodos de log por nivel
    // ---------------------------------------------------------------

    // Operación exitosa → nivel INFO (aparece en producción)
    public static void ok(Logger log, String modulo, String operacion, String descripcion, Object... params) {
        log.info(format(modulo, operacion, OK, descripcion), params);
    }

    // Fallo esperado (credenciales malas, recurso no encontrado) → nivel WARN
    public static void fail(Logger log, String modulo, String operacion, String descripcion, Object... params) {
        log.warn(format(modulo, operacion, FAIL, descripcion), params);
    }

    // Error inesperado → nivel ERROR con stacktrace
    public static void error(Logger log, String modulo, String operacion, String descripcion,
                             Throwable ex, Object... params) {
        log.error(format(modulo, operacion, ERROR, descripcion) + " | exception={}", appendAndReturn(params, ex.getMessage()), ex);
    }

    // Error inesperado sin excepción (cuando solo tenemos el mensaje)
    public static void error(Logger log, String modulo, String operacion, String descripcion, Object... params) {
        log.error(format(modulo, operacion, ERROR, descripcion), params);
    }

    // Información de debug (peticiones entrantes, parámetros, queries) → nivel DEBUG
    // Solo visible con logging.level.com.paperartgifts=DEBUG en application-dev.properties
    public static void debug(Logger log, String modulo, String operacion, String descripcion, Object... params) {
        log.debug(format(modulo, operacion, "DEBUG", descripcion), params);
    }

    // ---------------------------------------------------------------
    // Helpers internos
    // ---------------------------------------------------------------

    // Construye el prefijo estándar: [MÓDULO][OPERACIÓN][RESULTADO] descripción
    private static String format(String modulo, String operacion, String resultado, String descripcion) {
        return String.format("[%s][%s][%s] %s", modulo, operacion, resultado, descripcion);
    }

    // Añade un elemento al array de params para SLF4J (no modifica el original)
    private static Object[] appendAndReturn(Object[] original, Object extra) {
        Object[] extended = new Object[original.length + 1];
        System.arraycopy(original, 0, extended, 0, original.length);
        extended[original.length] = extra;
        return extended;
    }
}
