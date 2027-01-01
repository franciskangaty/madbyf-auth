package com.madbyf.auth.user.command.domain.aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import com.madbyf.auth.user.command.api.command.AccountCommand;
import com.madbyf.auth.user.command.domain.event.AccountEvent;
import com.madbyf.auth.user.command.domain.exception.AccountReferenceNotFoundException;
import com.madbyf.auth.user.command.domain.exception.AccountStateException;
import com.madbyf.auth.user.utils.enums.AccountStatus;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

/** Security-critical account aggregate. */
@Aggregate
public class AccountAggregate {

    @AggregateIdentifier
    private UUID accountId;

    private AccountStatus status;
    private final Set<UUID> profiles = new LinkedHashSet<>();
    private final Set<String> usernames = new LinkedHashSet<>();
    private final Set<String> contacts = new LinkedHashSet<>();
    private final Set<String> addresses = new LinkedHashSet<>();
    private UUID defaultProfileId;
    private String defaultUsername;
    private String defaultContact;
    private String defaultAddress;

    protected AccountAggregate() {}

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.ALWAYS)
    public void handle(AccountCommand.Register command) {
        apply(new AccountEvent.Registered(command.accountId()));
    }

    @CommandHandler
    public void handle(AccountCommand.LinkProfile command) {
        requireActive();
        if (profiles.contains(command.profileId())) {
            return;
        }
        apply(new AccountEvent.ProfileLinked(accountId, command.profileId()));
    }

    @CommandHandler
    public void handle(AccountCommand.SetDefaultProfile command) {
        requireActive();
        if (!profiles.contains(command.profileId())) {
            throw new AccountReferenceNotFoundException("Profile " + command.profileId() + " is not linked to account");
        }
        if (command.profileId().equals(defaultProfileId)) {
            return;
        }
        apply(new AccountEvent.DefaultProfileChanged(accountId, command.profileId()));
    }

    @CommandHandler
    public void handle(AccountCommand.LinkUsername command) {
        requireActive();
        if (usernames.contains(command.username())) {
            return;
        }
        apply(new AccountEvent.UsernameLinked(accountId, command.username()));
    }

    @CommandHandler
    public void handle(AccountCommand.SetDefaultUsername command) {
        requireActive();
        if (!usernames.contains(command.username())) {
            throw new AccountReferenceNotFoundException(
                    "Username " + command.username() + " is not linked to account");
        }
        if (command.username().equals(defaultUsername)) {
            return;
        }
        apply(new AccountEvent.DefaultUsernameChanged(accountId, command.username()));
    }

    @CommandHandler
    public void handle(AccountCommand.LinkContact command) {
        requireActive();
        if (contacts.contains(command.contactValue())) {
            return;
        }
        apply(new AccountEvent.ContactLinked(accountId, command.contactValue()));
    }

    @CommandHandler
    public void handle(AccountCommand.SetDefaultContact command) {
        requireActive();
        if (!contacts.contains(command.contactValue())) {
            throw new AccountReferenceNotFoundException(
                    "Contact " + command.contactValue() + " is not linked to account");
        }
        if (command.contactValue().equals(defaultContact)) {
            return;
        }
        apply(new AccountEvent.DefaultContactChanged(accountId, command.contactValue()));
    }

    @CommandHandler
    public void handle(AccountCommand.LinkAddress command) {
        requireActive();
        if (addresses.contains(command.addressKey())) {
            return;
        }
        apply(new AccountEvent.AddressLinked(accountId, command.addressKey()));
    }

    @CommandHandler
    public void handle(AccountCommand.SetDefaultAddress command) {
        requireActive();
        if (!addresses.contains(command.addressKey())) {
            throw new AccountReferenceNotFoundException(
                    "Address " + command.addressKey() + " is not linked to account");
        }
        if (command.addressKey().equals(defaultAddress)) {
            return;
        }
        apply(new AccountEvent.DefaultAddressChanged(accountId, command.addressKey()));
    }

    @CommandHandler
    public void handle(AccountCommand.Suspend command) {
        if (status != AccountStatus.ACTIVE) {
            throw new AccountStateException("Only an active account can be suspended");
        }
        apply(new AccountEvent.Suspended(accountId, command.reason()));
    }

    @CommandHandler
    public void handle(AccountCommand.Activate command) {
        if (status != AccountStatus.SUSPENDED) {
            throw new AccountStateException("Only a suspended account can be activated");
        }
        apply(new AccountEvent.Activated(accountId));
    }

    @CommandHandler
    public void handle(AccountCommand.Close command) {
        if (status == AccountStatus.CLOSED) {
            return;
        }
        apply(new AccountEvent.Closed(accountId));
    }

    private void requireActive() {
        if (status != AccountStatus.ACTIVE) {
            throw new AccountStateException("Account is not active");
        }
    }

    @EventSourcingHandler
    void on(AccountEvent.Registered event) {
        this.accountId = event.accountId();
        this.status = AccountStatus.ACTIVE;
    }

    @EventSourcingHandler
    void on(AccountEvent.ProfileLinked event) {
        profiles.add(event.profileId());
    }

    @EventSourcingHandler
    void on(AccountEvent.DefaultProfileChanged event) {
        defaultProfileId = event.profileId();
    }

    @EventSourcingHandler
    void on(AccountEvent.UsernameLinked event) {
        usernames.add(event.username());
    }

    @EventSourcingHandler
    void on(AccountEvent.DefaultUsernameChanged event) {
        defaultUsername = event.username();
    }

    @EventSourcingHandler
    void on(AccountEvent.ContactLinked event) {
        contacts.add(event.contactValue());
    }

    @EventSourcingHandler
    void on(AccountEvent.DefaultContactChanged event) {
        defaultContact = event.contactValue();
    }

    @EventSourcingHandler
    void on(AccountEvent.AddressLinked event) {
        addresses.add(event.addressKey());
    }

    @EventSourcingHandler
    void on(AccountEvent.DefaultAddressChanged event) {
        defaultAddress = event.addressKey();
    }

    @EventSourcingHandler
    void on(AccountEvent.Suspended event) {
        status = AccountStatus.SUSPENDED;
    }

    @EventSourcingHandler
    void on(AccountEvent.Activated event) {
        status = AccountStatus.ACTIVE;
    }

    @EventSourcingHandler
    void on(AccountEvent.Closed event) {
        status = AccountStatus.CLOSED;
    }
}
