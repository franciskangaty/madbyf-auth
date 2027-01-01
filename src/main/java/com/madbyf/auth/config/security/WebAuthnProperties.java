package com.madbyf.auth.config.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** WebAuthn relying-party settings supplied by application configuration. */
@Validated
@ConfigurationProperties("madbyf.security.webauthn")
public record WebAuthnProperties(
        @NotBlank String rpId,
        @NotBlank String rpName,
        @NotEmpty Set<@NotBlank String> allowedOrigins,
        boolean disableDefaultRegistrationPage) {}
