package com.madbyf.auth.user.saga.api.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commands of the registration process tracking aggregate. */
public final class UserRegistrationCommand {

    private UserRegistrationCommand() {}

    public record Start(
            @TargetAggregateIdentifier @NotNull UUID processId,
            @NotNull UUID accountId,
            @NotNull UUID profileId,
            @NotBlank String username,
            @NotBlank String contactValue,
            @NotBlank String contactType,
            @NotBlank String addressKey,
            @NotNull UUID geographicalUnitId,
            @NotBlank String line1,
            String line2,
            String postalCode,
            @NotBlank String city,
            @NotNull List<String> steps) {}

    public record CompleteStep(@TargetAggregateIdentifier @NotNull UUID processId, @NotBlank String step) {}

    public record FailStep(
            @TargetAggregateIdentifier @NotNull UUID processId, @NotBlank String step, @NotBlank String reason) {}
}
