package com.madbyf.auth.user.command.domain.event;

import java.util.UUID;

/** Events of the security-critical account aggregate. */
public final class AccountEvent {

    private AccountEvent() {}

    public record Registered(UUID accountId) {}

    public record ProfileLinked(UUID accountId, UUID profileId) {}

    public record DefaultProfileChanged(UUID accountId, UUID profileId) {}

    public record UsernameLinked(UUID accountId, String username) {}

    public record DefaultUsernameChanged(UUID accountId, String username) {}

    public record ContactLinked(UUID accountId, String contactValue) {}

    public record DefaultContactChanged(UUID accountId, String contactValue) {}

    public record AddressLinked(UUID accountId, String addressKey) {}

    public record DefaultAddressChanged(UUID accountId, String addressKey) {}

    public record Suspended(UUID accountId, String reason) {}

    public record Activated(UUID accountId) {}

    public record Closed(UUID accountId) {}
}
