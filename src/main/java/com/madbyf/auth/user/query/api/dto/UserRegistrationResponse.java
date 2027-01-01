package com.madbyf.auth.user.query.api.dto;

import java.util.UUID;

/** API response for a registration process. */
public record UserRegistrationResponse(
        UUID processId, UUID accountId, String status, String failedStep, String failureReason) {}
