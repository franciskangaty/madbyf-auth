package com.madbyf.auth.common.command.api.command;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commands of the shared address aggregate. */
public final class AddressCommand {

    private AddressCommand() {}

    public record Add(
            @TargetAggregateIdentifier @NotBlank String addressKey,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId,
            @NotNull UUID geographicalUnitId,
            @NotBlank String line1,
            String line2,
            String postalCode,
            @NotBlank String city) {}

    public record Verify(
            @TargetAggregateIdentifier @NotBlank String addressKey,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId) {}

    public record Remove(
            @TargetAggregateIdentifier @NotBlank String addressKey,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId) {}
}
