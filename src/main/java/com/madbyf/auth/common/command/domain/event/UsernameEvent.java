package com.madbyf.auth.common.command.domain.event;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.time.Instant;
import java.util.UUID;

/** Events of the shared username aggregate. */
public final class UsernameEvent {

    private UsernameEvent() {}

    public record Reserved(String username, OwnerType ownerType, UUID ownerId, Instant expiresAt) {}

    public record Assigned(String username, OwnerType ownerType, UUID ownerId) {}

    public record Verified(String username, OwnerType ownerType, UUID ownerId) {}

    public record Released(String username, OwnerType ownerType, UUID ownerId) {}

    public record Expired(String username, OwnerType ownerType, UUID ownerId) {}
}
