package com.madbyf.auth.common.query.projection.username;

import com.madbyf.auth.common.command.domain.event.UsernameEvent;
import com.madbyf.auth.common.query.model.UsernameView;
import com.madbyf.auth.common.query.repository.UsernameViewRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.AllowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;

/** Replayable read model for username ownership links. */
@Component
@ProcessingGroup("common-username-projection")
@AllowReplay
public class UsernameProjection {

    private final UsernameViewRepository repository;

    public UsernameProjection(UsernameViewRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(UsernameEvent.Reserved event) {
        repository.save(UsernameView.reserved(
                event.username(), event.ownerType(), event.ownerId(), event.expiresAt()));
    }

    @EventHandler
    public void on(UsernameEvent.Assigned event) {
        update(event.username(), event.ownerType(), event.ownerId(), UsernameView::assign);
    }

    @EventHandler
    public void on(UsernameEvent.Verified event) {
        update(event.username(), event.ownerType(), event.ownerId(), UsernameView::verify);
    }

    @EventHandler
    public void on(UsernameEvent.Released event) {
        update(event.username(), event.ownerType(), event.ownerId(), UsernameView::release);
    }

    @EventHandler
    public void on(UsernameEvent.Expired event) {
        update(event.username(), event.ownerType(), event.ownerId(), UsernameView::release);
    }

    @ResetHandler
    public void reset() {
        repository.deleteAllInBatch();
    }

    private void update(
            String username,
            com.madbyf.auth.common.command.domain.event.OwnerType ownerType,
            java.util.UUID ownerId,
            java.util.function.Consumer<UsernameView> change) {
        repository.findById(UsernameView.idFor(username, ownerType, ownerId)).ifPresent(view -> {
            change.accept(view);
            repository.save(view);
        });
    }
}
