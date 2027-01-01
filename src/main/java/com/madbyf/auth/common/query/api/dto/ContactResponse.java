package com.madbyf.auth.common.query.api.dto;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.utils.enums.VerificationState;
import java.util.UUID;

/** API response for one contact ownership link. */
public record ContactResponse(
        String contactValue,
        String contactType,
        OwnerType ownerType,
        UUID ownerId,
        VerificationState verificationState) {}
