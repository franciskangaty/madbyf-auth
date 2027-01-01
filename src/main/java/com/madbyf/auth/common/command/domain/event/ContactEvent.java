package com.madbyf.auth.common.command.domain.event;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.time.Instant;
import java.util.UUID;

/** Events of the shared contact aggregate. */
public final class ContactEvent {

    private ContactEvent() {}

    public record Reserved(
            String contactValue, String contactType, OwnerType ownerType, UUID ownerId, Instant expiresAt) {}

    public record Verified(String contactValue, OwnerType ownerType, UUID ownerId) {}

    public record Released(String contactValue, OwnerType ownerType, UUID ownerId) {}

    public record Expired(String contactValue, OwnerType ownerType, UUID ownerId) {}
}
