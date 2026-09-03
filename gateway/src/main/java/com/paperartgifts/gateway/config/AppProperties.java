package com.paperartgifts.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// @ConfigurationProperties sí sabe leer listas YAML — @Value no puede con secuencias YAML
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    // Rutas que no requieren JWT — se cargan desde app.public-routes en application.yml
    private List<String> publicRoutes = new ArrayList<>();

    public List<String> getPublicRoutes() {
        return publicRoutes;
    }

    public void setPublicRoutes(List<String> publicRoutes) {
        this.publicRoutes = publicRoutes;
    }
}
