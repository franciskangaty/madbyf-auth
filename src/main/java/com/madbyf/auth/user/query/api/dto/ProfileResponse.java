package com.madbyf.auth.user.query.api.dto;

import com.madbyf.auth.user.utils.enums.ProfileStatus;
import java.util.UUID;

/** API response for a profile; userId equals profileId. */
public record ProfileResponse(
        UUID userId,
        UUID accountId,
        String displayName,
        String bio,
        ProfileStatus status,
        boolean defaultProfile) {}
