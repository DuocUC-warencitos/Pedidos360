package io.github.roony11_1.kafka_admin_service.infrastructure.security;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoders;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtGrantedAuthoritiesConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import reactor.core.publisher.Mono;

@Configuration
@EnableReactiveMethodSecurity
public class SecurityConfig
{
    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}")
    private String issuerUri;

    @Value("${app.security.cors.allowed-origins:}")
    private List<String> allowedOrigins;

    @Value("${app.security.cors.enabled:true}")
    private boolean corsEnabled;

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http)
    {
        ServerHttpSecurity configured = http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers("/actuator/health").permitAll()
                .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .anyExchange().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtDecoder(reactiveJwtDecoder())
                    .jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );

        if (corsEnabled)
        {
            configured.cors(cors -> cors.configurationSource(corsConfigurationSource()));
        }

        return configured.build();
    }

    @Bean
    public ReactiveJwtDecoder reactiveJwtDecoder()
    {
        // Decoder perezoso: no contacta al issuer al arrancar (no exige JWT_ISSUER_URI
        // para levantar el contexto, p.ej. en tests); resuelve .well-known en el 1er uso.
        return new ReactiveJwtDecoder()
        {
            private volatile ReactiveJwtDecoder delegate;

            @Override
            public Mono<Jwt> decode(String token)
            {
                ReactiveJwtDecoder current = delegate;

                if (current == null)
                {
                    synchronized (this)
                    {
                        current = delegate;

                        if (current == null)
                        {
                            try
                            {
                                current = ReactiveJwtDecoders.fromIssuerLocation(issuerUri);
                                delegate = current;
                            }
                            catch (RuntimeException exception)
                            {
                                return Mono.error(new BadJwtException("No se pudo resolver el issuer JWT", exception));
                            }
                        }
                    }
                }

                return current.decode(token);
            }
        };
    }

    @Bean
    public ReactiveJwtAuthenticationConverter jwtAuthenticationConverter()
    {
        JwtGrantedAuthoritiesConverter scopesConverter = new JwtGrantedAuthoritiesConverter();

        Converter<Jwt, Collection<GrantedAuthority>> authoritiesConverter = jwt ->
        {
            List<GrantedAuthority> authorities = new ArrayList<>(scopesConverter.convert(jwt));
            List<String> roles = jwt.getClaimAsStringList("roles");

            if (roles != null)
            {
                roles.stream()
                    .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                    .forEach(authorities::add);
            }

            return authorities;
        };

        ReactiveJwtAuthenticationConverter converter = new ReactiveJwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
            new ReactiveJwtGrantedAuthoritiesConverterAdapter(authoritiesConverter));

        return converter;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource()
    {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOriginPatterns(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
