package com.madbyf.auth.common.command.domain.aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import com.madbyf.auth.common.command.api.command.ContactCommand;
import com.madbyf.auth.common.command.domain.event.ContactEvent;
import com.madbyf.auth.common.command.domain.exception.OwnershipNotFoundException;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.utils.enums.VerificationState;
import com.madbyf.auth.common.utils.record.OwnershipLink;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

/** Shared contact aggregate. Aggregate id is the normalized contact value; multiple owners are allowed. */
@Aggregate
public class ContactAggregate {

    @AggregateIdentifier
    private String contactValue;

    private String contactType;
    private final Map<String, OwnershipLink> owners = new LinkedHashMap<>();

    protected ContactAggregate() {}

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(ContactCommand.Reserve command) {
        String ownerKey = key(command.ownerType(), command.ownerId());
        OwnershipLink current = owners.get(ownerKey);
        if (current != null
                && (current.verificationState() == VerificationState.PENDING_VERIFICATION
                        || current.verificationState() == VerificationState.VERIFIED)) {
            return;
        }
        apply(new ContactEvent.Reserved(
                command.contactValue(),
                command.contactType(),
                command.ownerType(),
                command.ownerId(),
                command.expiresAt()));
    }

    @CommandHandler
    public void handle(ContactCommand.Verify command) {
        requireOwner(command.ownerType(), command.ownerId());
        if (owners.get(key(command.ownerType(), command.ownerId())).verificationState()
                == VerificationState.VERIFIED) {
            return;
        }
        apply(new ContactEvent.Verified(command.contactValue(), command.ownerType(), command.ownerId()));
    }

    @CommandHandler
    public void handle(ContactCommand.Release command) {
        String ownerKey = key(command.ownerType(), command.ownerId());
        OwnershipLink current = owners.get(ownerKey);
        if (current == null || current.verificationState() == VerificationState.RELEASED) {
            return;
        }
        apply(new ContactEvent.Released(command.contactValue(), command.ownerType(), command.ownerId()));
    }

    @CommandHandler
    public void handle(ContactCommand.Expire command) {
        owners.entrySet().stream()
                .filter(entry -> entry.getValue().verificationState() == VerificationState.PENDING_VERIFICATION)
                .filter(entry -> entry.getValue().expiresAt() != null
                        && !entry.getValue().expiresAt().isAfter(command.deadline()))
                .forEach(entry -> apply(new ContactEvent.Expired(
                        contactValue, entry.getValue().ownerType(), entry.getValue().ownerId())));
    }

    private void requireOwner(OwnerType ownerType, UUID ownerId) {
        OwnershipLink current = owners.get(key(ownerType, ownerId));
        if (current == null || current.verificationState() == VerificationState.RELEASED) {
            throw new OwnershipNotFoundException("Contact", contactValue, ownerType + ":" + ownerId);
        }
    }

    private static String key(OwnerType ownerType, UUID ownerId) {
        return ownerType + ":" + ownerId;
    }

    @EventSourcingHandler
    void on(ContactEvent.Reserved event) {
        this.contactValue = event.contactValue();
        this.contactType = event.contactType();
        owners.put(
                key(event.ownerType(), event.ownerId()),
                new OwnershipLink(
                        event.ownerType(), event.ownerId(), VerificationState.PENDING_VERIFICATION, event.expiresAt(), null));
    }

    @EventSourcingHandler
    void on(ContactEvent.Verified event) {
        this.contactValue = event.contactValue();
        owners.put(
                key(event.ownerType(), event.ownerId()),
                new OwnershipLink(event.ownerType(), event.ownerId(), VerificationState.VERIFIED, null, null));
    }

    @EventSourcingHandler
    void on(ContactEvent.Released event) {
        this.contactValue = event.contactValue();
        owners.computeIfPresent(key(event.ownerType(), event.ownerId()), (k, link) -> link.released());
    }

    @EventSourcingHandler
    void on(ContactEvent.Expired event) {
        this.contactValue = event.contactValue();
        owners.computeIfPresent(key(event.ownerType(), event.ownerId()), (k, link) -> link.released());
    }
}
