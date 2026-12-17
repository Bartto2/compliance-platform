package com.compliance.security;

import com.compliance.common.domain.DomainException;
import com.compliance.common.domain.TenantId;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Optional;

/**
 * Da acceso al tenant del usuario autenticado. Los adaptadores REST lo leen aquí
 * y lo pasan explícitamente a los casos de uso, para que el dominio no dependa de Spring Security.
 */
public class CurrentTenant {

    public static final String CLAIM = "tenant_id";

    /** Tenant del token actual. Falla si el usuario no tiene tenant asignado en Keycloak. */
    public TenantId get() {
        return find().orElseThrow(() ->
                new DomainException("TENANT_MISSING", "El usuario no tiene tenant asignado"));
    }

    /** Tenant del token actual, si lo hay (los administradores de plataforma pueden no tenerlo). */
    public Optional<TenantId> find() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(JwtAuthenticationToken.class::isInstance)
                .map(auth -> ((JwtAuthenticationToken) auth).getToken().getClaimAsString(CLAIM))
                .map(TenantId::of);
    }
}
