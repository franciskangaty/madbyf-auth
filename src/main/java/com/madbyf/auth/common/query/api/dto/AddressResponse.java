package com.madbyf.auth.common.query.api.dto;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.utils.enums.VerificationState;
import java.util.UUID;

/** API response for one address ownership link. */
public record AddressResponse(
        String addressKey,
        OwnerType ownerType,
        UUID ownerId,
        UUID geographicalUnitId,
        String line1,
        String line2,
        String postalCode,
        String city,
        VerificationState verificationState) {}
