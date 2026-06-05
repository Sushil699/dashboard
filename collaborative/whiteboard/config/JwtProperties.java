package com.collaborative.whiteboard.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Binds { jwt.secret} and { jwt.expiration-ms} from {application.yml}.
 * The secret must be long enough for HS256 (at least 256 bits / 32 bytes).
 */
@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    @NotBlank
    private String secret;

    @Min(60_000)
    private long expirationMs = 86_400_000L;
}
