package io.github.roony11_1.kafka_admin_service.infrastructure.security;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityConfigTest
{
    private final SecurityConfig securityConfig = new SecurityConfig();

    private AbstractAuthenticationToken convert(Jwt jwt)
    {
        ReactiveJwtAuthenticationConverter converter = securityConfig.jwtAuthenticationConverter();
        return converter.convert(jwt).block();
    }

    @Test
    void rolesClaimWithAdminProducesRoleAdmin()
    {
        AbstractAuthenticationToken token = convert(jwt(List.of("ADMIN")));

        assertThat(token).isNotNull();
        assertThat(token.getAuthorities())
            .extracting(Object::toString)
            .contains("ROLE_ADMIN");
    }

    @Test
    void rolesClaimWithOperadorProducesRoleOperador()
    {
        AbstractAuthenticationToken token = convert(jwt(List.of("OPERADOR")));

        assertThat(token).isNotNull();
        assertThat(token.getAuthorities())
            .extracting(Object::toString)
            .contains("ROLE_OPERADOR")
            .doesNotContain("ROLE_ADMIN");
    }

    @Test
    void lowercaseAndRolePrefixedRolesAreNormalized()
    {
        AbstractAuthenticationToken token = convert(jwt(List.of("admin", "ROLE_OPERADOR", " operador ")));

        assertThat(token).isNotNull();
        assertThat(token.getAuthorities())
            .extracting(Object::toString)
            .contains("ROLE_ADMIN", "ROLE_OPERADOR");
    }

    @Test
    void noRolesClaimYieldsNoRoleAdmin()
    {
        Jwt jwt = Jwt.withTokenValue("token")
            .header("alg", "RS256")
            .subject("user")
            .issuedAt(Instant.now().minusSeconds(10))
            .expiresAt(Instant.now().plusSeconds(3600))
            .build();

        AbstractAuthenticationToken token = convert(jwt);

        assertThat(token).isNotNull();
        assertThat(token.getAuthorities())
            .extracting(Object::toString)
            .doesNotContain("ROLE_ADMIN", "ROLE_OPERADOR");
    }

    private Jwt jwt(List<String> roles)
    {
        return Jwt.withTokenValue("token")
            .header("alg", "RS256")
            .subject("user")
            .claim("roles", roles)
            .issuedAt(Instant.now().minusSeconds(10))
            .expiresAt(Instant.now().plusSeconds(3600))
            .build();
    }
}
