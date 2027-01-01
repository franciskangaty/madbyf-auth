package com.madbyf.auth.user.saga.domain.aggregate;

import com.madbyf.auth.user.saga.api.command.UserRegistrationCommand;
import com.madbyf.auth.user.saga.domain.event.UserRegistrationEvent;
import com.madbyf.auth.user.saga.domain.exception.UserRegistrationClosedException;
import java.util.List;
import java.util.UUID;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserRegistrationAggregateTests {

    private final UUID processId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();
    private final UUID profileId = UUID.randomUUID();
    private FixtureConfiguration<UserRegistrationAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(UserRegistrationAggregate.class);
    }

    private UserRegistrationEvent.Started started(List<String> steps) {
        return new UserRegistrationEvent.Started(
                processId,
                accountId,
                profileId,
                "alex",
                "alex@example.com",
                "EMAIL",
                "addr",
                UUID.randomUUID(),
                "KG 1",
                null,
                "001",
                "Kigali",
                steps);
    }

    private UserRegistrationCommand.Start startCommand(List<String> steps) {
        return new UserRegistrationCommand.Start(
                processId,
                accountId,
                profileId,
                "alex",
                "alex@example.com",
                "EMAIL",
                "addr",
                UUID.randomUUID(),
                "KG 1",
                null,
                "001",
                "Kigali",
                steps);
    }

    @Test
    void completesOneStepPerCommandAndEndsWhenAllDone() {
        fixture.given(started(List.of("a", "b")))
                .when(new UserRegistrationCommand.CompleteStep(processId, "a"))
                .expectEvents(new UserRegistrationEvent.StepCompleted(processId, "a"));

        fixture.given(started(List.of("a")))
                .when(new UserRegistrationCommand.CompleteStep(processId, "a"))
                .expectEvents(
                        new UserRegistrationEvent.StepCompleted(processId, "a"),
                        new UserRegistrationEvent.Ended(processId, "COMPLETED"));
    }

    @Test
    void failStepTerminatesProcessImmediately() {
        fixture.given(started(List.of("a", "b")))
                .when(new UserRegistrationCommand.FailStep(processId, "a", "boom"))
                .expectEvents(
                        new UserRegistrationEvent.StepFailed(processId, "a", "boom"),
                        new UserRegistrationEvent.Ended(processId, "FAILED"));
    }

    @Test
    void rejectsStepAfterEnded() {
        fixture.given(started(List.of("a")), new UserRegistrationEvent.Ended(processId, "FAILED"))
                .when(new UserRegistrationCommand.CompleteStep(processId, "a"))
                .expectException(UserRegistrationClosedException.class);
    }
}
