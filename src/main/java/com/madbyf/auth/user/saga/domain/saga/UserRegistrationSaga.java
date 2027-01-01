package com.madbyf.auth.user.saga.domain.saga;

import static org.axonframework.modelling.saga.SagaLifecycle.associateWith;

import com.madbyf.auth.common.command.api.command.AddressCommand;
import com.madbyf.auth.common.command.api.command.ContactCommand;
import com.madbyf.auth.common.command.api.command.UsernameCommand;
import com.madbyf.auth.common.command.domain.event.AddressEvent;
import com.madbyf.auth.common.command.domain.event.ContactEvent;
import com.madbyf.auth.common.command.domain.event.UsernameEvent;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.user.command.api.command.AccountCommand;
import com.madbyf.auth.user.command.api.command.ProfileCommand;
import com.madbyf.auth.user.command.domain.event.AccountEvent;
import com.madbyf.auth.user.command.domain.event.ProfileEvent;
import com.madbyf.auth.user.saga.api.command.UserRegistrationCommand;
import com.madbyf.auth.user.saga.domain.event.UserRegistrationEvent;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.EndSaga;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Coordinates the user registration flow:
 * create account -> create profile -> mark default profile -> reserve username -> assign username -> contact
 * verification -> address verification.
 */
@Saga
public class UserRegistrationSaga {

    public static final String STEP_ACCOUNT = "account-created";
    public static final String STEP_PROFILE = "profile-created";
    public static final String STEP_DEFAULT_PROFILE = "default-profile-set";
    public static final String STEP_USERNAME_RESERVED = "username-reserved";
    public static final String STEP_USERNAME_ASSIGNED = "username-assigned";
    public static final String STEP_CONTACT_VERIFIED = "contact-verified";
    public static final String STEP_ADDRESS_VERIFIED = "address-verified";

    @Autowired
    private transient CommandGateway commandGateway;

    private UUID processId;
    private UUID accountId;
    private UUID profileId;
    private String username;
    private String contactValue;
    private String contactType;
    private String addressKey;
    private UUID geographicalUnitId;
    private String line1;
    private String line2;
    private String postalCode;
    private String city;
    private boolean failed;

    @StartSaga
    @SagaEventHandler(associationProperty = "processId")
    public void on(UserRegistrationEvent.Started event) {
        this.processId = event.processId();
        this.accountId = event.accountId();
        this.profileId = event.profileId();
        this.username = event.username();
        this.contactValue = event.contactValue();
        this.contactType = event.contactType();
        this.addressKey = event.addressKey();
        this.geographicalUnitId = event.geographicalUnitId();
        this.line1 = event.line1();
        this.line2 = event.line2();
        this.postalCode = event.postalCode();
        this.city = event.city();
        associateWith("accountId", event.accountId().toString());
        associateWith("ownerId", event.accountId().toString());
        dispatch(new AccountCommand.Register(event.accountId()), STEP_ACCOUNT);
    }

    @SagaEventHandler(associationProperty = "accountId")
    public void on(AccountEvent.Registered event) {
        if (failed || !event.accountId().equals(accountId)) {
            return;
        }
        dispatch(new ProfileCommand.Create(profileId, accountId, "Default"), STEP_PROFILE);
    }

    @SagaEventHandler(associationProperty = "accountId")
    public void on(ProfileEvent.Created event) {
        if (failed || !event.profileId().equals(profileId)) {
            return;
        }
        complete(STEP_PROFILE);
        try {
            commandGateway.sendAndWait(new AccountCommand.LinkProfile(accountId, profileId));
            dispatch(new AccountCommand.SetDefaultProfile(accountId, profileId), STEP_DEFAULT_PROFILE);
        } catch (RuntimeException failure) {
            fail(STEP_DEFAULT_PROFILE, failure);
        }
    }

    @SagaEventHandler(associationProperty = "accountId")
    public void on(AccountEvent.DefaultProfileChanged event) {
        if (failed || !event.profileId().equals(profileId)) {
            return;
        }
        complete(STEP_DEFAULT_PROFILE);
        dispatch(
                new UsernameCommand.Reserve(
                        username, OwnerType.ACCOUNT, accountId, Instant.now().plus(Duration.ofHours(1))),
                STEP_USERNAME_RESERVED);
    }

    @SagaEventHandler(associationProperty = "ownerId")
    public void on(UsernameEvent.Reserved event) {
        if (failed || !event.username().equals(username) || event.ownerType() != OwnerType.ACCOUNT) {
            return;
        }
        complete(STEP_USERNAME_RESERVED);
        dispatch(new UsernameCommand.Assign(username, OwnerType.ACCOUNT, accountId), STEP_USERNAME_ASSIGNED);
    }

    @SagaEventHandler(associationProperty = "ownerId")
    public void on(UsernameEvent.Assigned event) {
        if (failed || !event.username().equals(username) || event.ownerType() != OwnerType.ACCOUNT) {
            return;
        }
        complete(STEP_USERNAME_ASSIGNED);
        try {
            commandGateway.sendAndWait(new AccountCommand.LinkUsername(accountId, username));
            commandGateway.sendAndWait(new AccountCommand.SetDefaultUsername(accountId, username));
            commandGateway.sendAndWait(new AccountCommand.LinkContact(accountId, contactValue));
            commandGateway.sendAndWait(new AccountCommand.SetDefaultContact(accountId, contactValue));
            commandGateway.sendAndWait(new AccountCommand.LinkAddress(accountId, addressKey));
            commandGateway.sendAndWait(new AccountCommand.SetDefaultAddress(accountId, addressKey));
        } catch (RuntimeException failure) {
            fail(STEP_CONTACT_VERIFIED, failure);
            return;
        }
        dispatch(
                new ContactCommand.Reserve(
                        contactValue, contactType, OwnerType.ACCOUNT, accountId, Instant.now().plus(Duration.ofHours(1))),
                STEP_CONTACT_VERIFIED);
    }

    @SagaEventHandler(associationProperty = "ownerId")
    public void on(ContactEvent.Reserved event) {
        if (failed || !event.contactValue().equals(contactValue) || event.ownerType() != OwnerType.ACCOUNT) {
            return;
        }
        dispatch(new ContactCommand.Verify(contactValue, OwnerType.ACCOUNT, accountId), STEP_CONTACT_VERIFIED);
    }

    @SagaEventHandler(associationProperty = "ownerId")
    public void on(ContactEvent.Verified event) {
        if (failed || !event.contactValue().equals(contactValue) || event.ownerType() != OwnerType.ACCOUNT) {
            return;
        }
        complete(STEP_CONTACT_VERIFIED);
        dispatch(
                new AddressCommand.Add(
                        addressKey,
                        OwnerType.ACCOUNT,
                        accountId,
                        geographicalUnitId,
                        line1,
                        line2,
                        postalCode,
                        city),
                STEP_ADDRESS_VERIFIED);
    }

    @SagaEventHandler(associationProperty = "ownerId")
    public void on(AddressEvent.Added event) {
        if (failed || !event.addressKey().equals(addressKey) || event.ownerType() != OwnerType.ACCOUNT) {
            return;
        }
        dispatch(new AddressCommand.Verify(addressKey, OwnerType.ACCOUNT, accountId), STEP_ADDRESS_VERIFIED);
    }

    @SagaEventHandler(associationProperty = "ownerId")
    public void on(AddressEvent.Verified event) {
        if (failed || !event.addressKey().equals(addressKey) || event.ownerType() != OwnerType.ACCOUNT) {
            return;
        }
        complete(STEP_ADDRESS_VERIFIED);
    }

    @SagaEventHandler(associationProperty = "processId")
    public void on(UserRegistrationEvent.StepFailed event) {
        this.failed = true;
    }

    @EndSaga
    @SagaEventHandler(associationProperty = "processId")
    public void on(UserRegistrationEvent.Ended event) {
        // process complete or failed; saga ends here
    }

    private void complete(String step) {
        if (!failed) {
            commandGateway.send(new UserRegistrationCommand.CompleteStep(processId, step));
        }
    }

    private void dispatch(Object command, String step) {
        commandGateway.send(command).whenComplete((result, failure) -> {
            if (failure != null) {
                fail(step, failure);
            }
        });
    }

    private void fail(String step, Throwable failure) {
        if (failed) {
            return;
        }
        this.failed = true;
        String reason = failure == null ? "unknown" : String.valueOf(failure.getMessage());
        commandGateway.send(new UserRegistrationCommand.FailStep(processId, step, reason));
    }
}
