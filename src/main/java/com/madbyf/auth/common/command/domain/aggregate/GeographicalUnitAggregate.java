package com.madbyf.auth.common.command.domain.aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import com.madbyf.auth.common.command.api.command.GeographicalUnitCommand;
import com.madbyf.auth.common.command.domain.event.GeographicalUnitEvent;
import com.madbyf.auth.common.utils.enums.GeographicalUnitType;
import com.madbyf.auth.common.utils.enums.VerificationState;
import java.util.UUID;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

/** Shared geographical unit aggregate with verification state before use. */
@Aggregate
public class GeographicalUnitAggregate {

    @AggregateIdentifier
    private UUID unitId;

    private UUID parentId;
    private GeographicalUnitType type;
    private String code;
    private String name;
    private String countryCode;
    private VerificationState verificationState;

    protected GeographicalUnitAggregate() {}

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.ALWAYS)
    public void handle(GeographicalUnitCommand.Create command) {
        if (command.parentId() != null && command.parentId().equals(command.unitId())) {
            throw new IllegalArgumentException("A geographical unit cannot be its own parent");
        }
        apply(new GeographicalUnitEvent.Created(
                command.unitId(),
                command.parentId(),
                command.type(),
                command.code(),
                command.name(),
                command.countryCode()));
    }

    @CommandHandler
    public void handle(GeographicalUnitCommand.Verify command) {
        if (verificationState == VerificationState.VERIFIED) {
            return;
        }
        if (verificationState == VerificationState.REJECTED || verificationState == VerificationState.RETIRED) {
            throw new IllegalStateException("Cannot verify geographical unit in state " + verificationState);
        }
        apply(new GeographicalUnitEvent.Verified(unitId));
    }

    @CommandHandler
    public void handle(GeographicalUnitCommand.Reject command) {
        if (verificationState == VerificationState.REJECTED) {
            return;
        }
        apply(new GeographicalUnitEvent.Rejected(unitId, command.reason()));
    }

    @CommandHandler
    public void handle(GeographicalUnitCommand.Retire command) {
        if (verificationState == VerificationState.RETIRED) {
            return;
        }
        apply(new GeographicalUnitEvent.Retired(unitId));
    }

    @EventSourcingHandler
    void on(GeographicalUnitEvent.Created event) {
        this.unitId = event.unitId();
        this.parentId = event.parentId();
        this.type = event.type();
        this.code = event.code();
        this.name = event.name();
        this.countryCode = event.countryCode();
        this.verificationState = VerificationState.PENDING_VERIFICATION;
    }

    @EventSourcingHandler
    void on(GeographicalUnitEvent.Verified event) {
        this.verificationState = VerificationState.VERIFIED;
    }

    @EventSourcingHandler
    void on(GeographicalUnitEvent.Rejected event) {
        this.verificationState = VerificationState.REJECTED;
    }

    @EventSourcingHandler
    void on(GeographicalUnitEvent.Retired event) {
        this.verificationState = VerificationState.RETIRED;
    }
}
