package com.madbyf.auth.user.saga.domain.saga;

import com.madbyf.auth.user.command.api.command.AccountCommand;
import com.madbyf.auth.user.saga.domain.event.UserRegistrationEvent;
import java.util.List;
import java.util.UUID;
import org.axonframework.test.saga.SagaTestFixture;
import org.junit.jupiter.api.Test;

class UserRegistrationSagaTests {

    @Test
    void startedRegistrationDispatchesAccountCreation() {
        UUID processId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        UUID unit = UUID.randomUUID();
        var fixture = new SagaTestFixture<>(UserRegistrationSaga.class);

        fixture.givenNoPriorActivity()
                .whenPublishingA(new UserRegistrationEvent.Started(
                        processId,
                        accountId,
                        profileId,
                        "alex",
                        "alex@example.com",
                        "EMAIL",
                        "address-key",
                        unit,
                        "KG 1",
                        null,
                        "001",
                        "Kigali",
                        List.of(
                                UserRegistrationSaga.STEP_ACCOUNT,
                                UserRegistrationSaga.STEP_PROFILE,
                                UserRegistrationSaga.STEP_DEFAULT_PROFILE,
                                UserRegistrationSaga.STEP_USERNAME_RESERVED,
                                UserRegistrationSaga.STEP_USERNAME_ASSIGNED,
                                UserRegistrationSaga.STEP_CONTACT_VERIFIED,
                                UserRegistrationSaga.STEP_ADDRESS_VERIFIED)))
                .expectActiveSagas(1)
                .expectDispatchedCommands(new AccountCommand.Register(accountId));
    }
}
