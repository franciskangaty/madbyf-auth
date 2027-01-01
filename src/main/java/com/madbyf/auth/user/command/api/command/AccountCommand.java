package com.madbyf.auth.user.command.api.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commands of the security-critical account aggregate. */
public final class AccountCommand {

    private AccountCommand() {}

    public record Register(@TargetAggregateIdentifier @NotNull UUID accountId) {}

    public record LinkProfile(@TargetAggregateIdentifier @NotNull UUID accountId, @NotNull UUID profileId) {}

    public record SetDefaultProfile(@TargetAggregateIdentifier @NotNull UUID accountId, @NotNull UUID profileId) {}

    public record LinkUsername(@TargetAggregateIdentifier @NotNull UUID accountId, @NotBlank String username) {}

    public record SetDefaultUsername(@TargetAggregateIdentifier @NotNull UUID accountId, @NotBlank String username) {}

    public record LinkContact(@TargetAggregateIdentifier @NotNull UUID accountId, @NotBlank String contactValue) {}

    public record SetDefaultContact(@TargetAggregateIdentifier @NotNull UUID accountId, @NotBlank String contactValue) {}

    public record LinkAddress(@TargetAggregateIdentifier @NotNull UUID accountId, @NotBlank String addressKey) {}

    public record SetDefaultAddress(@TargetAggregateIdentifier @NotNull UUID accountId, @NotBlank String addressKey) {}

    public record Suspend(@TargetAggregateIdentifier @NotNull UUID accountId, @NotBlank String reason) {}

    public record Activate(@TargetAggregateIdentifier @NotNull UUID accountId) {}

    public record Close(@TargetAggregateIdentifier @NotNull UUID accountId) {}
}
