package com.madbyf.auth.common.command.domain.aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import com.madbyf.auth.common.command.api.command.UsernameCommand;
import com.madbyf.auth.common.command.domain.event.UsernameEvent;
import com.madbyf.auth.common.command.domain.exception.OwnershipNotFoundException;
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

/** Shared username aggregate. Aggregate id is the normalized username. */
@Aggregate
public class UsernameAggregate {

    @AggregateIdentifier
    private String username;

    private final Map<String, OwnershipLink> owners = new LinkedHashMap<>();

    protected UsernameAggregate() {}

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(UsernameCommand.Reserve command) {
        String ownerKey = key(command.ownerType(), command.ownerId());
        OwnershipLink current = owners.get(ownerKey);
        if (current != null
                && (current.verificationState() == VerificationState.PENDING_VERIFICATION
                        || current.verificationState() == VerificationState.VERIFIED)) {
            return;
        }
        apply(new UsernameEvent.Reserved(
                command.username(), command.ownerType(), command.ownerId(), command.expiresAt()));
    }

    @CommandHandler
    public void handle(UsernameCommand.Assign command) {
        requireOwner(command.ownerType(), command.ownerId());
        if (owners.get(key(command.ownerType(), command.ownerId())).verificationState()
                == VerificationState.VERIFIED) {
            return;
        }
        apply(new UsernameEvent.Assigned(command.username(), command.ownerType(), command.ownerId()));
    }

    @CommandHandler
    public void handle(UsernameCommand.Verify command) {
        requireOwner(command.ownerType(), command.ownerId());
        if (owners.get(key(command.ownerType(), command.ownerId())).verificationState()
                == VerificationState.VERIFIED) {
            return;
        }
        apply(new UsernameEvent.Verified(command.username(), command.ownerType(), command.ownerId()));
    }

    @CommandHandler
    public void handle(UsernameCommand.Release command) {
        String ownerKey = key(command.ownerType(), command.ownerId());
        OwnershipLink current = owners.get(ownerKey);
        if (current == null || current.verificationState() == VerificationState.RELEASED) {
            return;
        }
        apply(new UsernameEvent.Released(command.username(), command.ownerType(), command.ownerId()));
    }

    @CommandHandler
    public void handle(UsernameCommand.Expire command) {
        owners.entrySet().stream()
                .filter(entry -> entry.getValue().verificationState() == VerificationState.PENDING_VERIFICATION)
                .filter(entry -> entry.getValue().expiresAt() != null
                        && !entry.getValue().expiresAt().isAfter(command.deadline()))
                .forEach(entry -> apply(new UsernameEvent.Expired(
                        username, entry.getValue().ownerType(), entry.getValue().ownerId())));
    }

    private void requireOwner(com.madbyf.auth.common.command.domain.event.OwnerType ownerType, UUID ownerId) {
        OwnershipLink current = owners.get(key(ownerType, ownerId));
        if (current == null || current.verificationState() == VerificationState.RELEASED) {
            throw new OwnershipNotFoundException("Username", username, ownerType + ":" + ownerId);
        }
    }

    private static String key(com.madbyf.auth.common.command.domain.event.OwnerType ownerType, UUID ownerId) {
        return ownerType + ":" + ownerId;
    }

    @EventSourcingHandler
    void on(UsernameEvent.Reserved event) {
        this.username = event.username();
        owners.put(
                key(event.ownerType(), event.ownerId()),
                new OwnershipLink(
                        event.ownerType(), event.ownerId(), VerificationState.PENDING_VERIFICATION, event.expiresAt(), null));
    }

    @EventSourcingHandler
    void on(UsernameEvent.Assigned event) {
        this.username = event.username();
        owners.put(
                key(event.ownerType(), event.ownerId()),
                new OwnershipLink(event.ownerType(), event.ownerId(), VerificationState.VERIFIED, null, null));
    }

    @EventSourcingHandler
    void on(UsernameEvent.Verified event) {
        this.username = event.username();
        owners.put(
                key(event.ownerType(), event.ownerId()),
                new OwnershipLink(event.ownerType(), event.ownerId(), VerificationState.VERIFIED, null, null));
    }

    @EventSourcingHandler
    void on(UsernameEvent.Released event) {
        this.username = event.username();
        owners.computeIfPresent(
                key(event.ownerType(), event.ownerId()), (k, link) -> link.released());
    }

    @EventSourcingHandler
    void on(UsernameEvent.Expired event) {
        this.username = event.username();
        owners.computeIfPresent(
                key(event.ownerType(), event.ownerId()), (k, link) -> link.released());
    }
}
