package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String OAUTH2_AUTH = "KeycloakAuth";

    @Value("${app.api-server:http://localhost:8083}")
    private String apiServer;

    @Value("${app.security.keycloak.realm:psicologia-realm}")
    private String realm;

    @Value("${app.security.keycloak.auth-server-url:http://localhost:8081}")
    private String authServerUrl;

    @Bean
    public OpenAPI sgeiOpenAPI() {
        String baseRealmUrl =
                authServerUrl + "/realms/" + realm + "/protocol/openid-connect";

        SecurityScheme keycloakScheme = new SecurityScheme()
                .type(SecurityScheme.Type.OAUTH2)
                .flows(new OAuthFlows()
                        .authorizationCode(new OAuthFlow()
                                .authorizationUrl(baseRealmUrl + "/auth")
                                .tokenUrl(baseRealmUrl + "/token")
                                .refreshUrl(baseRealmUrl + "/token")
                                .scopes(new Scopes()
                                        .addString("openid", "OpenID scope")
                                        .addString("profile", "Profile scope")
                                        .addString("email", "Email scope"))));

        return new OpenAPI()
                .addServersItem(new Server()
                        .url(apiServer)
                        .description("Backend API"))
                .addSecurityItem(new SecurityRequirement().addList(OAUTH2_AUTH))
                .components(new Components()
                        .addSecuritySchemes(OAUTH2_AUTH, keycloakScheme))
                .info(new Info()
                        .title("MCSV HISTORIAS CLINICAS")
                        .description("Servicios REST del sistema de historias clinicas")
                        .version("v1.0")
                        .contact(new Contact().name("Fernando Chimarro"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .externalDocs(new ExternalDocumentation()
                        .description("Documentacion de endpoints")
                        .url("https://springdoc.org/"));
    }
}