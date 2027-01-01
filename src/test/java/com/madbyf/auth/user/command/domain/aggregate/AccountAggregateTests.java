package com.madbyf.auth.user.command.domain.aggregate;

import com.madbyf.auth.user.command.api.command.AccountCommand;
import com.madbyf.auth.user.command.domain.event.AccountEvent;
import com.madbyf.auth.user.command.domain.exception.AccountReferenceNotFoundException;
import com.madbyf.auth.user.command.domain.exception.AccountStateException;
import java.util.UUID;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountAggregateTests {

    private final UUID accountId = UUID.randomUUID();
    private final UUID profileId = UUID.randomUUID();
    private FixtureConfiguration<AccountAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(AccountAggregate.class);
    }

    @Test
    void registersAccount() {
        fixture.givenNoPriorActivity()
                .when(new AccountCommand.Register(accountId))
                .expectEvents(new AccountEvent.Registered(accountId));
    }

    @Test
    void defaultProfileMustBeLinked() {
        fixture.given(new AccountEvent.Registered(accountId))
                .when(new AccountCommand.SetDefaultProfile(accountId, profileId))
                .expectException(AccountReferenceNotFoundException.class);

        fixture.given(new AccountEvent.Registered(accountId), new AccountEvent.ProfileLinked(accountId, profileId))
                .when(new AccountCommand.SetDefaultProfile(accountId, profileId))
                .expectEvents(new AccountEvent.DefaultProfileChanged(accountId, profileId));
    }

    @Test
    void ownsDefaultChildReferences() {
        fixture.given(new AccountEvent.Registered(accountId))
                .when(new AccountCommand.LinkUsername(accountId, "alex"))
                .expectEvents(new AccountEvent.UsernameLinked(accountId, "alex"));
        fixture.given(new AccountEvent.Registered(accountId), new AccountEvent.UsernameLinked(accountId, "alex"))
                .when(new AccountCommand.SetDefaultUsername(accountId, "alex"))
                .expectEvents(new AccountEvent.DefaultUsernameChanged(accountId, "alex"));
    }

    @Test
    void enforcesAccountLifecycle() {
        fixture.given(new AccountEvent.Registered(accountId))
                .when(new AccountCommand.Suspend(accountId, "fraud"))
                .expectEvents(new AccountEvent.Suspended(accountId, "fraud"));
        fixture.given(new AccountEvent.Registered(accountId), new AccountEvent.Suspended(accountId, "fraud"))
                .when(new AccountCommand.Suspend(accountId, "again"))
                .expectException(AccountStateException.class);
        fixture.given(new AccountEvent.Registered(accountId))
                .when(new AccountCommand.Close(accountId))
                .expectEvents(new AccountEvent.Closed(accountId));
    }
}
