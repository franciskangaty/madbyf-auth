package com.madbyf.auth.common.command.domain.event;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.util.UUID;

/** Events of the shared address aggregate. */
public final class AddressEvent {

    private AddressEvent() {}

    public record Added(
            String addressKey,
            OwnerType ownerType,
            UUID ownerId,
            UUID geographicalUnitId,
            String line1,
            String line2,
            String postalCode,
            String city) {}

    public record Verified(String addressKey, OwnerType ownerType, UUID ownerId) {}

    public record Removed(String addressKey, OwnerType ownerType, UUID ownerId) {}
}
