package com.madbyf.auth.user.command.domain.aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import com.madbyf.auth.user.command.api.command.ProfileCommand;
import com.madbyf.auth.user.command.domain.event.ProfileEvent;
import com.madbyf.auth.user.command.domain.exception.ProfileStateException;
import com.madbyf.auth.user.utils.enums.ProfileStatus;
import java.util.UUID;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

/** Business profile aggregate; aggregate id is the profile id exposed as userId. */
@Aggregate
public class ProfileAggregate {

    @AggregateIdentifier
    private UUID profileId;

    private UUID accountId;
    private String displayName;
    private String bio;
    private ProfileStatus status;

    protected ProfileAggregate() {}

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.ALWAYS)
    public void handle(ProfileCommand.Create command) {
        apply(new ProfileEvent.Created(command.profileId(), command.accountId(), command.displayName()));
    }

    @CommandHandler
    public void handle(ProfileCommand.UpdateDetails command) {
        requireActive();
        if (command.displayName().equals(displayName)
                && java.util.Objects.equals(command.bio(), bio)) {
            throw new ProfileStateException("Profile details are unchanged");
        }
        apply(new ProfileEvent.DetailsUpdated(profileId, command.displayName(), command.bio()));
    }

    @CommandHandler
    public void handle(ProfileCommand.Suspend command) {
        if (status != ProfileStatus.ACTIVE) {
            throw new ProfileStateException("Only an active profile can be suspended");
        }
        apply(new ProfileEvent.Suspended(profileId));
    }

    @CommandHandler
    public void handle(ProfileCommand.Activate command) {
        if (status != ProfileStatus.SUSPENDED) {
            throw new ProfileStateException("Only a suspended profile can be activated");
        }
        apply(new ProfileEvent.Activated(profileId));
    }

    @CommandHandler
    public void handle(ProfileCommand.Close command) {
        if (status == ProfileStatus.CLOSED) {
            return;
        }
        apply(new ProfileEvent.Closed(profileId));
    }

    private void requireActive() {
        if (status != ProfileStatus.ACTIVE) {
            throw new ProfileStateException("Profile is not active");
        }
    }

    @EventSourcingHandler
    void on(ProfileEvent.Created event) {
        this.profileId = event.profileId();
        this.accountId = event.accountId();
        this.displayName = event.displayName();
        this.status = ProfileStatus.ACTIVE;
    }

    @EventSourcingHandler
    void on(ProfileEvent.DetailsUpdated event) {
        this.displayName = event.displayName();
        this.bio = event.bio();
    }

    @EventSourcingHandler
    void on(ProfileEvent.Suspended event) {
        this.status = ProfileStatus.SUSPENDED;
    }

    @EventSourcingHandler
    void on(ProfileEvent.Activated event) {
        this.status = ProfileStatus.ACTIVE;
    }

    @EventSourcingHandler
    void on(ProfileEvent.Closed event) {
        this.status = ProfileStatus.CLOSED;
    }
}
