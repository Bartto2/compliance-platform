package com.compliance.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KeycloakJwtConverterTest {

    private final KeycloakJwtConverter converter = new KeycloakJwtConverter();

    @Test
    void mapsRealmRolesToSpringRoles() {
        var auth = converter.convert(jwt(Map.of("roles", List.of("tenant-admin", "tenant-user"))));

        assertThat(auth.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_tenant-admin", "ROLE_tenant-user");
        assertThat(auth.getName()).isEqualTo("demo");
    }

    @Test
    void tokenWithoutRealmAccessHasNoRoles() {
        assertThat(converter.convert(jwt(null)).getAuthorities()).isEmpty();
    }

    private static Jwt jwt(Map<String, Object> realmAccess) {
        var builder = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .claim("preferred_username", "demo")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60));
        if (realmAccess != null) {
            builder.claim("realm_access", realmAccess);
        }
        return builder.build();
    }
}
