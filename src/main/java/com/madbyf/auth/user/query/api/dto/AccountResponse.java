package com.madbyf.auth.user.query.api.dto;

import com.madbyf.auth.user.utils.enums.AccountStatus;
import java.util.UUID;

/** API response for an account. */
public record AccountResponse(
        UUID accountId,
        AccountStatus status,
        UUID defaultProfileId,
        String defaultUsername,
        String defaultContact,
        String defaultAddress) {}
