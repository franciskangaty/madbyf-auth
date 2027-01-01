package com.madbyf.auth.common.command.domain.aggregate;

import static org.assertj.core.api.Assertions.assertThat;

import com.madbyf.auth.common.command.api.command.UsernameCommand;
import com.madbyf.auth.common.command.domain.event.UsernameEvent;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.command.domain.exception.OwnershipNotFoundException;
import java.time.Instant;
import java.util.UUID;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UsernameAggregateTests {

    private final UUID owner = UUID.randomUUID();
    private Instant expiresAt;
    private FixtureConfiguration<UsernameAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(UsernameAggregate.class);
        expiresAt = Instant.parse("2027-01-01T12:00:00Z");
    }

    @Test
    void reservesAndAssignsUsername() {
        fixture.givenNoPriorActivity()
                .when(new UsernameCommand.Reserve("alex", OwnerType.ACCOUNT, owner, expiresAt))
                .expectEvents(new UsernameEvent.Reserved("alex", OwnerType.ACCOUNT, owner, expiresAt));
    }

    @Test
    void assignsReservedUsername() {
        fixture.given(new UsernameEvent.Reserved("alex", OwnerType.ACCOUNT, owner, expiresAt))
                .when(new UsernameCommand.Assign("alex", OwnerType.ACCOUNT, owner))
                .expectEvents(new UsernameEvent.Assigned("alex", OwnerType.ACCOUNT, owner));
    }

    @Test
    void releasesAndExpiresUsername() {
        fixture.given(new UsernameEvent.Reserved("alex", OwnerType.ACCOUNT, owner, expiresAt))
                .when(new UsernameCommand.Release("alex", OwnerType.ACCOUNT, owner))
                .expectEvents(new UsernameEvent.Released("alex", OwnerType.ACCOUNT, owner));

        fixture.given(new UsernameEvent.Reserved("alex", OwnerType.ACCOUNT, owner, expiresAt))
                .when(new UsernameCommand.Expire("alex", expiresAt))
                .expectEvents(new UsernameEvent.Expired("alex", OwnerType.ACCOUNT, owner));
    }

    @Test
    void rejectsAssignWithoutOwnership() {
        fixture.given(new UsernameEvent.Reserved("alex", OwnerType.ACCOUNT, owner, expiresAt))
                .when(new UsernameCommand.Assign("alex", OwnerType.ACCOUNT, UUID.randomUUID()))
                .expectException(OwnershipNotFoundException.class);
    }

    @Test
    void multipleOwnersCanReferenceSameUsername() {
        UUID profileOwner = UUID.randomUUID();
        fixture.given(new UsernameEvent.Reserved("alex", OwnerType.ACCOUNT, owner, expiresAt))
                .when(new UsernameCommand.Reserve("alex", OwnerType.PROFILE, profileOwner, expiresAt))
                .expectEvents(new UsernameEvent.Reserved("alex", OwnerType.PROFILE, profileOwner, expiresAt));
    }
}
