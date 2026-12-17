package com.compliance.security;

/** Roles del realm {@code compliance} de Keycloak. Usar en {@code @PreAuthorize("hasRole(...)")}. */
public final class Roles {

    public static final String PLATFORM_ADMIN = "platform-admin";
    public static final String TENANT_ADMIN = "tenant-admin";
    public static final String TENANT_USER = "tenant-user";
    public static final String PARTNER_PROFESSIONAL = "partner-professional";

    private Roles() {
    }
}
