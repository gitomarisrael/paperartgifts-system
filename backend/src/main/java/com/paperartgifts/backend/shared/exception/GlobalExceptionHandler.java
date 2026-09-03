package com.paperartgifts.backend.shared.exception;

import com.paperartgifts.backend.shared.logging.AppLogger;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// @RestControllerAdvice intercepta excepciones lanzadas en cualquier @RestController
// Sin esto, Spring devolvería un HTML de error genérico en lugar de JSON estructurado
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String SISTEMA = "SISTEMA";

    // ---------------------------------------------------------------
    // 404 — Recurso no encontrado
    // ---------------------------------------------------------------
    // Se activa cuando algún service lanza: throw new EntityNotFoundException("Producto no encontrado")
    // En lugar de un 500 genérico, el cliente recibe un 404 con un mensaje claro
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(EntityNotFoundException ex) {
        AppLogger.fail(log, SISTEMA, "DETAIL", "recurso no encontrado | msg={}", ex.getMessage());
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(buildError(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    // ---------------------------------------------------------------
    // 400 — Datos de entrada inválidos (@Valid falló)
    // ---------------------------------------------------------------
    // Se activa cuando un @RequestBody no pasa las validaciones (@NotBlank, @Min, etc.)
    // Devuelve un mapa con cada campo que falló y su mensaje de error
    // Ejemplo de respuesta:
    // {
    //   "status": 400,
    //   "errores": { "nombre": "no debe estar vacío", "precio": "debe ser mayor que 0" }
    // }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {

        Map<String, String> errores = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errores.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        AppLogger.fail(log, SISTEMA, "VALIDATE", "datos de entrada inválidos | campos={}", errores.keySet());

        Map<String, Object> body = buildError(HttpStatus.BAD_REQUEST, "Datos de entrada inválidos");
        body.put("errores", errores);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // ---------------------------------------------------------------
    // 500 — Error interno inesperado
    // ---------------------------------------------------------------
    // Captura cualquier RuntimeException no manejada por los handlers anteriores
    // Evita que el stacktrace interno llegue al cliente (información sensible)
    // 400 — regla de negocio violada (stock insuficiente, producto inactivo, etc.)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException ex) {
        AppLogger.fail(log, SISTEMA, "VALIDATE", "regla de negocio violada | msg={}", ex.getMessage());
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(buildError(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(RuntimeException ex) {
        AppLogger.error(log, SISTEMA, "RUNTIME", "excepción no manejada", ex);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor"));
    }

    // ---------------------------------------------------------------
    // Helper: construye el cuerpo de error estándar
    // ---------------------------------------------------------------
    // Todos los errores tienen la misma estructura para que el frontend los maneje de forma uniforme:
    // { "timestamp": "...", "status": 404, "mensaje": "..." }
    private Map<String, Object> buildError(HttpStatus status, String mensaje) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("mensaje", mensaje);
        return body;
    }
}
