package com.compliance.common.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Identificador del cliente de la plataforma (empresa suelta, gestoría o colegio profesional).
 * Coincide con el claim {@code tenant_id} del token de Keycloak.
 */
public record TenantId(UUID value) {

    public TenantId {
        Objects.requireNonNull(value, "tenantId es obligatorio");
    }

    public static TenantId of(String raw) {
        return new TenantId(UUID.fromString(raw));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
