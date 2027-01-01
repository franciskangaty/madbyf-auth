package com.madbyf.auth.user.command.domain.aggregate;

import com.madbyf.auth.user.command.api.command.ProfileCommand;
import com.madbyf.auth.user.command.domain.event.ProfileEvent;
import com.madbyf.auth.user.command.domain.exception.ProfileStateException;
import java.util.UUID;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProfileAggregateTests {

    private final UUID accountId = UUID.randomUUID();
    private final UUID profileId = UUID.randomUUID();
    private FixtureConfiguration<ProfileAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(ProfileAggregate.class);
    }

    @Test
    void createsAndUpdatesProfileBusinessState() {
        fixture.givenNoPriorActivity()
                .when(new ProfileCommand.Create(profileId, accountId, "Alex"))
                .expectEvents(new ProfileEvent.Created(profileId, accountId, "Alex"));
        fixture.given(new ProfileEvent.Created(profileId, accountId, "Alex"))
                .when(new ProfileCommand.UpdateDetails(profileId, "Alex K", "Bio"))
                .expectEvents(new ProfileEvent.DetailsUpdated(profileId, "Alex K", "Bio"));
    }

    @Test
    void rejectsUnchangedDetails() {
        fixture.given(new ProfileEvent.Created(profileId, accountId, "Alex"))
                .when(new ProfileCommand.UpdateDetails(profileId, "Alex", null))
                .expectException(ProfileStateException.class);
    }

    @Test
    void suspendsAndActivatesProfile() {
        fixture.given(new ProfileEvent.Created(profileId, accountId, "Alex"))
                .when(new ProfileCommand.Suspend(profileId))
                .expectEvents(new ProfileEvent.Suspended(profileId));
        fixture.given(new ProfileEvent.Created(profileId, accountId, "Alex"), new ProfileEvent.Suspended(profileId))
                .when(new ProfileCommand.Activate(profileId))
                .expectEvents(new ProfileEvent.Activated(profileId));
    }
}
