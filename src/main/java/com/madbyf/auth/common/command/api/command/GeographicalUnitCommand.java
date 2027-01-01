package com.madbyf.auth.common.command.api.command;

import com.madbyf.auth.common.utils.enums.GeographicalUnitType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commands of the shared geographical unit aggregate. */
public final class GeographicalUnitCommand {

    private GeographicalUnitCommand() {}

    public record Create(
            @TargetAggregateIdentifier @NotNull UUID unitId,
            UUID parentId,
            @NotNull GeographicalUnitType type,
            @NotBlank String code,
            @NotBlank String name,
            @NotBlank String countryCode) {}

    public record Verify(@TargetAggregateIdentifier @NotNull UUID unitId) {}

    public record Reject(@TargetAggregateIdentifier @NotNull UUID unitId, @NotBlank String reason) {}

    public record Retire(@TargetAggregateIdentifier @NotNull UUID unitId) {}
}
