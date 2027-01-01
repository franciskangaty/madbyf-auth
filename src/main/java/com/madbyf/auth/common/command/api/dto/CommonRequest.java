package com.madbyf.auth.common.command.api.dto;

import com.madbyf.auth.common.utils.enums.GeographicalUnitType;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

/** Request bodies for common aggregate endpoints. */
public final class CommonRequest {

    private CommonRequest() {}

    public record ReserveUsername(
            @NotNull OwnerType ownerType, @NotNull UUID ownerId, Instant expiresAt) {}

    public record Owner(@NotNull OwnerType ownerType, @NotNull UUID ownerId) {}

    public record ReserveContact(
            @NotBlank String contactType,
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId,
            Instant expiresAt) {}

    public record AddAddress(
            @NotNull OwnerType ownerType,
            @NotNull UUID ownerId,
            @NotNull UUID geographicalUnitId,
            @NotBlank String line1,
            String line2,
            String postalCode,
            @NotBlank String city) {}

    public record CreateGeographicalUnit(
            UUID parentId,
            @NotNull GeographicalUnitType type,
            @NotBlank String code,
            @NotBlank String name,
            @NotBlank String countryCode) {}

    public record Reject(@NotBlank String reason) {}

    public record Expire(@NotNull Instant deadline) {}
}
