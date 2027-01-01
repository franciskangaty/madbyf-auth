package com.madbyf.auth.common.command.api.command;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commands of the shared username aggregate. */
public final class UsernameCommand {

    private UsernameCommand() {}

    public record Reserve(
            @TargetAggregateIdentifier @NotBlank String username,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId,
            Instant expiresAt) {}

    public record Assign(
            @TargetAggregateIdentifier @NotBlank String username,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId) {}

    public record Verify(
            @TargetAggregateIdentifier @NotBlank String username,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId) {}

    public record Release(
            @TargetAggregateIdentifier @NotBlank String username,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId) {}

    public record Expire(@TargetAggregateIdentifier @NotBlank String username, @NotNull Instant deadline) {}
}
