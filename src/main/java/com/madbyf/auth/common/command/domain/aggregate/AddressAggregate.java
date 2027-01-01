package com.madbyf.auth.common.command.domain.aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import com.madbyf.auth.common.command.api.command.AddressCommand;
import com.madbyf.auth.common.command.domain.event.AddressEvent;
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

/** Shared address aggregate. Aggregate id is the normalized address key. */
@Aggregate
public class AddressAggregate {

    @AggregateIdentifier
    private String addressKey;

    private UUID geographicalUnitId;
    private String line1;
    private String line2;
    private String postalCode;
    private String city;
    private final Map<String, OwnershipLink> owners = new LinkedHashMap<>();

    protected AddressAggregate() {}

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(AddressCommand.Add command) {
        String ownerKey = key(command.ownerType(), command.ownerId());
        OwnershipLink current = owners.get(ownerKey);
        if (current != null
                && (current.verificationState() == VerificationState.PENDING_VERIFICATION
                        || current.verificationState() == VerificationState.VERIFIED)) {
            return;
        }
        apply(new AddressEvent.Added(
                command.addressKey(),
                command.ownerType(),
                command.ownerId(),
                command.geographicalUnitId(),
                command.line1(),
                command.line2(),
                command.postalCode(),
                command.city()));
    }

    @CommandHandler
    public void handle(AddressCommand.Verify command) {
        requireOwner(command.ownerType(), command.ownerId());
        if (owners.get(key(command.ownerType(), command.ownerId())).verificationState()
                == VerificationState.VERIFIED) {
            return;
        }
        apply(new AddressEvent.Verified(command.addressKey(), command.ownerType(), command.ownerId()));
    }

    @CommandHandler
    public void handle(AddressCommand.Remove command) {
        String ownerKey = key(command.ownerType(), command.ownerId());
        OwnershipLink current = owners.get(ownerKey);
        if (current == null || current.verificationState() == VerificationState.RELEASED) {
            return;
        }
        apply(new AddressEvent.Removed(command.addressKey(), command.ownerType(), command.ownerId()));
    }

    private void requireOwner(OwnerType ownerType, UUID ownerId) {
        OwnershipLink current = owners.get(key(ownerType, ownerId));
        if (current == null || current.verificationState() == VerificationState.RELEASED) {
            throw new OwnershipNotFoundException("Address", addressKey, ownerType + ":" + ownerId);
        }
    }

    private static String key(OwnerType ownerType, UUID ownerId) {
        return ownerType + ":" + ownerId;
    }

    @EventSourcingHandler
    void on(AddressEvent.Added event) {
        this.addressKey = event.addressKey();
        this.geographicalUnitId = event.geographicalUnitId();
        this.line1 = event.line1();
        this.line2 = event.line2();
        this.postalCode = event.postalCode();
        this.city = event.city();
        owners.put(
                key(event.ownerType(), event.ownerId()),
                new OwnershipLink(
                        event.ownerType(), event.ownerId(), VerificationState.PENDING_VERIFICATION, null, null));
    }

    @EventSourcingHandler
    void on(AddressEvent.Verified event) {
        this.addressKey = event.addressKey();
        owners.put(
                key(event.ownerType(), event.ownerId()),
                new OwnershipLink(event.ownerType(), event.ownerId(), VerificationState.VERIFIED, null, null));
    }

    @EventSourcingHandler
    void on(AddressEvent.Removed event) {
        this.addressKey = event.addressKey();
        owners.computeIfPresent(key(event.ownerType(), event.ownerId()), (k, link) -> link.released());
    }
}
