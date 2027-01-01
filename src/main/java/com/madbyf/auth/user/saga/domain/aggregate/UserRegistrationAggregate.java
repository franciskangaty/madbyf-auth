package com.madbyf.auth.user.saga.domain.aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import com.madbyf.auth.user.saga.api.command.UserRegistrationCommand;
import com.madbyf.auth.user.saga.domain.event.UserRegistrationEvent;
import com.madbyf.auth.user.saga.domain.exception.UserRegistrationClosedException;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * Registration process tracking aggregate.
 *
 * <p>One CompleteStep command completes exactly one step. A FailStep terminates the process (and saga) immediately
 * when a failure is found.
 */
@Aggregate
public class UserRegistrationAggregate {

    @AggregateIdentifier
    private UUID processId;

    private UUID accountId;
    private final Set<String> pending = new LinkedHashSet<>();
    private final Set<String> completed = new LinkedHashSet<>();
    private final Set<String> failed = new LinkedHashSet<>();
    private String outcome;
    private boolean ended;

    protected UserRegistrationAggregate() {}

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.ALWAYS)
    public void handle(UserRegistrationCommand.Start command) {
        apply(new UserRegistrationEvent.Started(
                command.processId(),
                command.accountId(),
                command.profileId(),
                command.username(),
                command.contactValue(),
                command.contactType(),
                command.addressKey(),
                command.geographicalUnitId(),
                command.line1(),
                command.line2(),
                command.postalCode(),
                command.city(),
                command.steps()));
    }

    @CommandHandler
    public void handle(UserRegistrationCommand.CompleteStep command) {
        if (ended) {
            throw new UserRegistrationClosedException("Registration process " + processId + " is already ended");
        }
        if (!pending.contains(command.step())) {
            return;
        }
        apply(new UserRegistrationEvent.StepCompleted(processId, command.step()));
        if (pending.isEmpty()) {
            apply(new UserRegistrationEvent.Ended(processId, "COMPLETED"));
        }
    }

    @CommandHandler
    public void handle(UserRegistrationCommand.FailStep command) {
        if (ended) {
            throw new UserRegistrationClosedException("Registration process " + processId + " is already ended");
        }
        apply(new UserRegistrationEvent.StepFailed(processId, command.step(), command.reason()));
        apply(new UserRegistrationEvent.Ended(processId, "FAILED"));
    }

    @EventSourcingHandler
    void on(UserRegistrationEvent.Started event) {
        this.processId = event.processId();
        this.accountId = event.accountId();
        this.pending.addAll(event.steps());
    }

    @EventSourcingHandler
    void on(UserRegistrationEvent.StepCompleted event) {
        this.pending.remove(event.step());
        this.completed.add(event.step());
    }

    @EventSourcingHandler
    void on(UserRegistrationEvent.StepFailed event) {
        this.failed.add(event.step());
    }

    @EventSourcingHandler
    void on(UserRegistrationEvent.Ended event) {
        this.outcome = event.outcome();
        this.ended = true;
        if ("FAILED".equals(event.outcome())) {
            this.pending.clear();
        }
    }
}
