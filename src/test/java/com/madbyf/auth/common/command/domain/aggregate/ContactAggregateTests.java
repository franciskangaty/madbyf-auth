package com.madbyf.auth.common.command.domain.aggregate;

import com.madbyf.auth.common.command.api.command.ContactCommand;
import com.madbyf.auth.common.command.domain.event.ContactEvent;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.command.domain.exception.OwnershipNotFoundException;
import java.time.Instant;
import java.util.UUID;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ContactAggregateTests {

    private final UUID account = UUID.randomUUID();
    private final UUID profile = UUID.randomUUID();
    private Instant expiresAt;
    private FixtureConfiguration<ContactAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(ContactAggregate.class);
        expiresAt = Instant.parse("2027-01-01T12:00:00Z");
    }

    @Test
    void reservesAndVerifiesContact() {
        fixture.givenNoPriorActivity()
                .when(new ContactCommand.Reserve("+250788000000", "PHONE", OwnerType.ACCOUNT, account, expiresAt))
                .expectEvents(new ContactEvent.Reserved(
                        "+250788000000", "PHONE", OwnerType.ACCOUNT, account, expiresAt));
        fixture.given(new ContactEvent.Reserved(
                        "+250788000000", "PHONE", OwnerType.ACCOUNT, account, expiresAt))
                .when(new ContactCommand.Verify("+250788000000", OwnerType.ACCOUNT, account))
                .expectEvents(new ContactEvent.Verified("+250788000000", OwnerType.ACCOUNT, account));
    }

    @Test
    void contactCanBeOwnedByMultipleOwnersWithIndependentVerification() {
        fixture.given(new ContactEvent.Reserved(
                        "alex@example.com", "EMAIL", OwnerType.ACCOUNT, account, expiresAt))
                .when(new ContactCommand.Reserve(
                        "alex@example.com", "EMAIL", OwnerType.PROFILE, profile, expiresAt))
                .expectEvents(new ContactEvent.Reserved(
                        "alex@example.com", "EMAIL", OwnerType.PROFILE, profile, expiresAt));
    }

    @Test
    void rejectsVerifyForOwnerWithoutLink() {
        fixture.given(new ContactEvent.Reserved(
                        "alex@example.com", "EMAIL", OwnerType.ACCOUNT, account, expiresAt))
                .when(new ContactCommand.Verify("alex@example.com", OwnerType.PROFILE, profile))
                .expectException(OwnershipNotFoundException.class);
    }
}
