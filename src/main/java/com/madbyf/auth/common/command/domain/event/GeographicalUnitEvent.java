package com.madbyf.auth.common.command.domain.event;

import com.madbyf.auth.common.utils.enums.GeographicalUnitType;
import java.util.UUID;

/** Events of the shared geographical unit aggregate. */
public final class GeographicalUnitEvent {

    private GeographicalUnitEvent() {}

    public record Created(
            UUID unitId,
            UUID parentId,
            GeographicalUnitType type,
            String code,
            String name,
            String countryCode) {}

    public record Verified(UUID unitId) {}

    public record Rejected(UUID unitId, String reason) {}

    public record Retired(UUID unitId) {}
}
