package com.madbyf.auth.common.command.domain.aggregate;

import com.madbyf.auth.common.command.api.command.GeographicalUnitCommand;
import com.madbyf.auth.common.command.domain.event.GeographicalUnitEvent;
import com.madbyf.auth.common.utils.enums.GeographicalUnitType;
import java.util.UUID;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GeographicalUnitAggregateTests {

    private final UUID unitId = UUID.randomUUID();
    private FixtureConfiguration<GeographicalUnitAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(GeographicalUnitAggregate.class);
    }

    @Test
    void createsThenVerifiesUnit() {
        var created = new GeographicalUnitEvent.Created(
                unitId, null, GeographicalUnitType.COUNTRY, "RW", "Rwanda", "RW");
        fixture.givenNoPriorActivity()
                .when(new GeographicalUnitCommand.Create(
                        unitId, null, GeographicalUnitType.COUNTRY, "RW", "Rwanda", "RW"))
                .expectEvents(created);
        fixture.given(created)
                .when(new GeographicalUnitCommand.Verify(unitId))
                .expectEvents(new GeographicalUnitEvent.Verified(unitId));
    }

    @Test
    void rejectsSelfAsParent() {
        fixture.givenNoPriorActivity()
                .when(new GeographicalUnitCommand.Create(
                        unitId, unitId, GeographicalUnitType.DISTRICT, "D", "D", "RW"))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void rejectsAndRetiresUnit() {
        var created = new GeographicalUnitEvent.Created(
                unitId, null, GeographicalUnitType.COUNTRY, "RW", "Rwanda", "RW");
        fixture.given(created)
                .when(new GeographicalUnitCommand.Reject(unitId, "invalid"))
                .expectEvents(new GeographicalUnitEvent.Rejected(unitId, "invalid"));
        fixture.given(created)
                .when(new GeographicalUnitCommand.Retire(unitId))
                .expectEvents(new GeographicalUnitEvent.Retired(unitId));
    }
}
