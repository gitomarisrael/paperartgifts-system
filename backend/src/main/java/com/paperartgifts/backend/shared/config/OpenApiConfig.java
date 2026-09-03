package com.paperartgifts.backend.shared.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        // Esquema de producción: cookie httpOnly que envía el navegador tras el login
        SecurityScheme cookieAuth = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.COOKIE)
                .name("access_token");

        // Esquemas de desarrollo: simulan los headers que inyecta el Gateway
        // Rellenar en Swagger → Authorize: X-User-Id=1, X-User-Role=ADMIN
        SecurityScheme devUserId = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name("X-User-Id")
                .description("Solo dev — ID del usuario (ej: 1). En producción lo inyecta el Gateway.");

        SecurityScheme devUserRole = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name("X-User-Role")
                .description("Solo dev — Rol: ADMIN, VENDEDOR o CLIENTE. En producción lo inyecta el Gateway.");

        // addSecurityItem aplica los esquemas a TODOS los endpoints de forma garantizada
        return new OpenAPI()
                .info(new Info()
                        .title("PaperArtGifts API")
                        .version("1.0")
                        .description("Sistema de gestión para papelería"))
                .addServersItem(new Server().url("http://localhost:8081"))
                .components(new Components()
                        .addSecuritySchemes("cookieAuth", cookieAuth)
                        .addSecuritySchemes("devUserId", devUserId)
                        .addSecuritySchemes("devUserRole", devUserRole))
                // Aplica devUserId y devUserRole globalmente — Swagger los enviará en cada request
                .addSecurityItem(new SecurityRequirement()
                        .addList("devUserId")
                        .addList("devUserRole"));
    }
}
