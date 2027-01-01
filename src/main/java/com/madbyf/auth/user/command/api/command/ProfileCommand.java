package com.madbyf.auth.user.command.api.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commands of the business profile aggregate. Profile id is the external userId. */
public final class ProfileCommand {

    private ProfileCommand() {}

    public record Create(
            @TargetAggregateIdentifier @NotNull UUID profileId,
            @NotNull UUID accountId,
            @NotBlank String displayName) {}

    public record UpdateDetails(
            @TargetAggregateIdentifier @NotNull UUID profileId,
            @NotBlank String displayName,
            String bio) {}

    public record Suspend(@TargetAggregateIdentifier @NotNull UUID profileId) {}

    public record Activate(@TargetAggregateIdentifier @NotNull UUID profileId) {}

    public record Close(@TargetAggregateIdentifier @NotNull UUID profileId) {}
}
