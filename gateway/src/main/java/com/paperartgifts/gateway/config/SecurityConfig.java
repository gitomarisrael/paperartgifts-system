package com.paperartgifts.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

// Spring Security reactivo (WebFlux) viene como transitiva de Spring Cloud Gateway.
// Lo configuramos aquí para que no bloquee nada — nuestro JwtGatewayFilter ya valida el JWT.
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
            // CSRF no aplica en un gateway stateless
            .csrf(csrf -> csrf.disable())
            // Sin login de formulario ni HTTP Basic
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())
            // Todo el tráfico pasa — la autenticación real la hace JwtGatewayFilter
            .authorizeExchange(exchanges -> exchanges
                .anyExchange().permitAll()
            );
        return http.build();
    }
}
