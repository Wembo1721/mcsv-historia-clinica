package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.config.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
public class JwtAutenticacionConfiguracion extends JwtAuthenticationConverter {

    private static final String CLIENT_ID = "psicologia_client_back_id";
    private static final String ROLE_PREFIX = "ROLE_";

    public JwtAutenticacionConfiguracion() {
        setJwtGrantedAuthoritiesConverter(this::obtenerAuthorities);
    }

    private Collection<GrantedAuthority> obtenerAuthorities(Jwt jwt) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        JwtGrantedAuthoritiesConverter scopeConverter = new JwtGrantedAuthoritiesConverter();
        Collection<GrantedAuthority> scopeAuthorities = scopeConverter.convert(jwt);
        if (scopeAuthorities != null) {
            authorities.addAll(scopeAuthorities);
        }

        agregarRolesDelCliente(jwt, authorities);
        agregarRolesDelRealm(jwt, authorities);

        return authorities;
    }

    @SuppressWarnings("unchecked")
    private void agregarRolesDelCliente(Jwt jwt, Set<GrantedAuthority> authorities) {
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess == null) {
            return;
        }

        Object clientObject = resourceAccess.get(CLIENT_ID);
        if (!(clientObject instanceof Map<?, ?> client)) {
            return;
        }

        Object rolesObject = client.get("roles");
        if (!(rolesObject instanceof Collection<?> roles)) {
            return;
        }

        for (Object roleObject : roles) {
            if (!(roleObject instanceof String role)) continue;
            String normalized = role.trim();
            if (!normalized.isEmpty()) {
                authorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + normalized));
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void agregarRolesDelRealm(Jwt jwt, Set<GrantedAuthority> authorities) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null) {
            return;
        }

        Object rolesObject = realmAccess.get("roles");
        if (!(rolesObject instanceof Collection<?> roles)) {
            return;
        }

        for (Object roleObject : roles) {
            if (!(roleObject instanceof String role)) continue;
            String normalized = role.trim();
            if (!normalized.isEmpty()) {
                authorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + normalized));
            }
        }
    }
}