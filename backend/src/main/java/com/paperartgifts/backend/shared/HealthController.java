package com.paperartgifts.backend.shared;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// @RestController = @Controller + @ResponseBody
// Le dice a Spring que esta clase maneja requests HTTP y que cada método
// devuelve directamente el cuerpo de la respuesta (no una vista HTML)
@RestController
public class HealthController {

    // GET /health — ruta pública declarada en SecurityConfig
    // Railway y Docker llaman este endpoint cada ciertos segundos para saber si el servidor está vivo
    // Si responde 200 → el servicio está sano. Si no responde → Railway lo reinicia automáticamente
    @GetMapping("/health")
    public Map<String, String> health() {

        // Map.of() crea un mapa inmutable con pares clave-valor
        // Spring lo serializa automáticamente a JSON: {"status":"ok","service":"backend"}
        return Map.of(
            "status", "ok",
            "service", "backend"
        );
    }
}
