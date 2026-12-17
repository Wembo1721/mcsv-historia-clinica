package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.config.security;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAutenticacionConfiguracion jwtAuthConverter;

    @Value("${app.security.public-paths:/actuator/health,/error}")
    private String[] publicPaths;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, RutasSeguridadConfiguracion rutasSeguridadConfiguracion) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(normalize(rutasSeguridadConfiguracion.getRutasPublicas())).permitAll()

                .requestMatchers(HttpMethod.POST,
                        "/pacientes/{id}/alta",
                        "/pacientes/{id}/en-tratamiento",
                        "/pacientes/{id}/activar",
                        "/pacientes/cedula/{cedula}/alta",
                        "/pacientes/cedula/{cedula}/en-tratamiento",
                        "/pacientes/cedula/{cedula}/activar"
                ).hasAnyAuthority(
                        "ROLE_" + Roles.getAdminRole(),
                        "ROLE_" + Roles.getTempRole(),
                        "ROLE_" + Roles.getClientRole()
                )

                .requestMatchers("/pacientes/**").authenticated()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter))
            );

        return http.build();
    }

    private String[] normalize(String... paths) {
        if (paths == null) return new String[0];

        return Arrays.stream(paths)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(p -> !p.isEmpty())
                .map(p -> p.startsWith("/") ? p : "/" + p)
                .toArray(String[]::new);
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:4200",   // Angular
                "http://localhost:8081"    // Keycloak
        ));

        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}