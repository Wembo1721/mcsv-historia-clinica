package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.config.security;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.stereotype.Component;

@Component
@Getter
public class RutasSeguridadConfiguracion {

    private String[] rutasPublicas;
    private String[] rutasAdmin;
    private String[] rutasCliente;

    @PostConstruct
    public void init() {
        rutasPublicas = new String[]{
                "/actuator/health",
                "/error",
                "/swagger-ui.html",
                "/swagger-ui/**",
                "/v3/api-docs",
                "/v3/api-docs/**"
        };

        rutasAdmin = new String[]{
                "/pacientes/**",
                "/historias/**",
                "/psicologos/**",
                "/citas/**",
                "/auditorias/**"
        };

        rutasCliente = new String[]{
                "/historias/**"
        };
    }
}