package com.madbyf.auth.user.saga.domain.service;

import com.madbyf.auth.user.saga.api.command.UserRegistrationCommand;
import com.madbyf.auth.user.saga.domain.saga.UserRegistrationSaga;
import java.util.List;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

@Service
public class UserRegistrationService {

    public static final List<String> STEPS = List.of(
            UserRegistrationSaga.STEP_ACCOUNT,
            UserRegistrationSaga.STEP_PROFILE,
            UserRegistrationSaga.STEP_DEFAULT_PROFILE,
            UserRegistrationSaga.STEP_USERNAME_RESERVED,
            UserRegistrationSaga.STEP_USERNAME_ASSIGNED,
            UserRegistrationSaga.STEP_CONTACT_VERIFIED,
            UserRegistrationSaga.STEP_ADDRESS_VERIFIED);

    private final CommandGateway commandGateway;

    public UserRegistrationService(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public UUID start(
            UUID accountId,
            UUID profileId,
            String username,
            String contactValue,
            String contactType,
            String addressKey,
            UUID geographicalUnitId,
            String line1,
            String line2,
            String postalCode,
            String city) {
        return start(
                UUID.randomUUID(),
                accountId,
                profileId,
                username,
                contactValue,
                contactType,
                addressKey,
                geographicalUnitId,
                line1,
                line2,
                postalCode,
                city);
    }

    public UUID start(
            UUID processId,
            UUID accountId,
            UUID profileId,
            String username,
            String contactValue,
            String contactType,
            String addressKey,
            UUID geographicalUnitId,
            String line1,
            String line2,
            String postalCode,
            String city) {
        commandGateway.sendAndWait(new UserRegistrationCommand.Start(
                processId,
                accountId,
                profileId,
                username,
                contactValue,
                contactType,
                addressKey,
                geographicalUnitId,
                line1,
                line2,
                postalCode,
                city,
                STEPS));
        return processId;
    }
}
