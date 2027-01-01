package com.madbyf.auth.user.query.api.dto;

import java.util.UUID;

/** Response returned when a registration process starts. */
public record RegistrationStartedResponse(UUID processId) {}
