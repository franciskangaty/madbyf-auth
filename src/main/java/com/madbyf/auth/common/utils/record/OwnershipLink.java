package com.madbyf.auth.common.utils.record;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.utils.enums.VerificationState;
import java.time.Instant;
import java.util.UUID;

/** Ownership reference from a shared aggregate to a parent account, profile or group. */
public record OwnershipLink(
        OwnerType ownerType,
        UUID ownerId,
        VerificationState verificationState,
        Instant expiresAt,
        Instant verifiedAt) {

    public OwnershipLink verified(Instant at) {
        return new OwnershipLink(ownerType, ownerId, VerificationState.VERIFIED, null, at);
    }

    public OwnershipLink released() {
        return new OwnershipLink(ownerType, ownerId, VerificationState.RELEASED, expiresAt, verifiedAt);
    }
}
