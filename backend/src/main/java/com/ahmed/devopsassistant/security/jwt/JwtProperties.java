package com.ahmed.devopsassistant.security.jwt;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Binds app.jwt.* configuration (see application.yml). The secret MUST be
 * overridden via the JWT_SECRET environment variable outside local dev —
 * application-prod.yml intentionally provides no default, so a missing
 * secret fails application startup rather than silently using a weak key.
 */
@Component
@ConfigurationProperties(prefix = "app.jwt")
@Getter
@Setter
public class JwtProperties {

    private String secret;
    private long accessTokenExpirationMs;
    private long refreshTokenExpirationMs;
}
