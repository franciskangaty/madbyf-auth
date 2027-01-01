package com.madbyf.auth.common.query.projection.contact;

import com.madbyf.auth.common.command.domain.event.ContactEvent;
import com.madbyf.auth.common.query.model.ContactView;
import com.madbyf.auth.common.query.repository.ContactViewRepository;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.util.UUID;
import java.util.function.Consumer;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.AllowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;

/** Replayable read model for contact ownership links. */
@Component
@ProcessingGroup("common-contact-projection")
@AllowReplay
public class ContactProjection {

    private final ContactViewRepository repository;

    public ContactProjection(ContactViewRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(ContactEvent.Reserved event) {
        repository.save(ContactView.reserved(
                event.contactValue(),
                event.contactType(),
                event.ownerType(),
                event.ownerId(),
                event.expiresAt()));
    }

    @EventHandler
    public void on(ContactEvent.Verified event) {
        update(event.contactValue(), event.ownerType(), event.ownerId(), ContactView::verify);
    }

    @EventHandler
    public void on(ContactEvent.Released event) {
        update(event.contactValue(), event.ownerType(), event.ownerId(), ContactView::release);
    }

    @EventHandler
    public void on(ContactEvent.Expired event) {
        update(event.contactValue(), event.ownerType(), event.ownerId(), ContactView::release);
    }

    @ResetHandler
    public void reset() {
        repository.deleteAllInBatch();
    }

    private void update(
            String value, OwnerType ownerType, UUID ownerId, Consumer<ContactView> change) {
        repository.findById(ContactView.idFor(value, ownerType, ownerId)).ifPresent(view -> {
            change.accept(view);
            repository.save(view);
        });
    }
}
