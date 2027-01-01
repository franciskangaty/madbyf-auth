package com.madbyf.auth.user.command.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** Request bodies for user module endpoints. */
public final class UserRequest {

    private UserRequest() {}

    public record DefaultProfile(@NotNull UUID profileId) {}

    public record DefaultUsername(@NotBlank String username) {}

    public record DefaultContact(@NotBlank String contactValue) {}

    public record DefaultAddress(@NotBlank String addressKey) {}

    public record CreateProfile(@NotNull UUID accountId, @NotBlank String displayName) {}

    public record UpdateProfile(@NotBlank String displayName, String bio) {}

    public record StartRegistration(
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
            @NotBlank String city) {}
}
