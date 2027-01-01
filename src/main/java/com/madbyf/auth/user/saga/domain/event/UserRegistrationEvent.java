package com.madbyf.auth.user.saga.domain.event;

import java.util.List;
import java.util.UUID;

/** Events of the registration process tracking aggregate. */
public final class UserRegistrationEvent {

    private UserRegistrationEvent() {}

    public record Started(
            UUID processId,
            UUID accountId,
            UUID profileId,
            String username,
            String contactValue,
            String contactType,
            String addressKey,
            UUID geographicalUnitId,
            String line1,
            String line2,
            String postalCode,
            String city,
            List<String> steps) {}

    public record StepCompleted(UUID processId, String step) {}

    public record StepFailed(UUID processId, String step, String reason) {}

    public record Ended(UUID processId, String outcome) {}
}
