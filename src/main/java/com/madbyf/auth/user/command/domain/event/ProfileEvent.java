package com.madbyf.auth.user.command.domain.event;

import java.util.UUID;

/** Events of the business profile aggregate. */
public final class ProfileEvent {

    private ProfileEvent() {}

    public record Created(UUID profileId, UUID accountId, String displayName) {}

    public record DetailsUpdated(UUID profileId, String displayName, String bio) {}

    public record Suspended(UUID profileId) {}

    public record Activated(UUID profileId) {}

    public record Closed(UUID profileId) {}
}
