package com.madbyf.auth.user.query.projection.registration;

import com.madbyf.auth.user.query.model.UserRegistrationView;
import com.madbyf.auth.user.query.repository.UserRegistrationViewRepository;
import com.madbyf.auth.user.saga.domain.event.UserRegistrationEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.AllowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;

/** Replayable read model for registration processes. */
@Component
@ProcessingGroup("user-registration-projection")
@AllowReplay
public class UserRegistrationProjection {

    private final UserRegistrationViewRepository repository;

    public UserRegistrationProjection(UserRegistrationViewRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(UserRegistrationEvent.Started event) {
        repository.save(UserRegistrationView.started(event.processId(), event.accountId()));
    }

    @EventHandler
    public void on(UserRegistrationEvent.StepFailed event) {
        repository.findById(event.processId()).ifPresent(view -> {
            view.stepFailed(event);
            repository.save(view);
        });
    }

    @EventHandler
    public void on(UserRegistrationEvent.Ended event) {
        repository.findById(event.processId()).ifPresent(view -> {
            view.ended(event);
            repository.save(view);
        });
    }

    @ResetHandler
    public void reset() {
        repository.deleteAllInBatch();
    }
}
