package com.madbyf.auth.common.query.api.dto;

import com.madbyf.auth.common.utils.enums.GeographicalUnitType;
import com.madbyf.auth.common.utils.enums.VerificationState;
import java.util.UUID;

/** API response for a geographical unit. */
public record GeographicalUnitResponse(
        UUID unitId,
        UUID parentId,
        GeographicalUnitType type,
        String code,
        String name,
        String countryCode,
        VerificationState verificationState) {}
