package com.madbyf.auth.common.command.api.command;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commands of the shared contact aggregate. */
public final class ContactCommand {

    private ContactCommand() {}

    public record Reserve(
            @TargetAggregateIdentifier @NotBlank String contactValue,
            @NotBlank String contactType,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId,
            Instant expiresAt) {}

    public record Verify(
            @TargetAggregateIdentifier @NotBlank String contactValue,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId) {}

    public record Release(
            @TargetAggregateIdentifier @NotBlank String contactValue,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId) {}

    public record Expire(@TargetAggregateIdentifier @NotBlank String contactValue, @NotNull Instant deadline) {}
}
