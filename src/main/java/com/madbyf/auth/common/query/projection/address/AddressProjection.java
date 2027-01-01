package com.madbyf.auth.common.query.projection.address;

import com.madbyf.auth.common.command.domain.event.AddressEvent;
import com.madbyf.auth.common.query.model.AddressView;
import com.madbyf.auth.common.query.repository.AddressViewRepository;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.util.UUID;
import java.util.function.Consumer;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.AllowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;

/** Replayable read model for address ownership links. */
@Component
@ProcessingGroup("common-address-projection")
@AllowReplay
public class AddressProjection {

    private final AddressViewRepository repository;

    public AddressProjection(AddressViewRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(AddressEvent.Added event) {
        repository.save(AddressView.added(
                event.addressKey(),
                event.ownerType(),
                event.ownerId(),
                event.geographicalUnitId(),
                event.line1(),
                event.line2(),
                event.postalCode(),
                event.city()));
    }

    @EventHandler
    public void on(AddressEvent.Verified event) {
        update(event.addressKey(), event.ownerType(), event.ownerId(), AddressView::verify);
    }

    @EventHandler
    public void on(AddressEvent.Removed event) {
        update(event.addressKey(), event.ownerType(), event.ownerId(), AddressView::remove);
    }

    @ResetHandler
    public void reset() {
        repository.deleteAllInBatch();
    }

    private void update(
            String addressKey, OwnerType ownerType, UUID ownerId, Consumer<AddressView> change) {
        repository.findById(AddressView.idFor(addressKey, ownerType, ownerId)).ifPresent(view -> {
            change.accept(view);
            repository.save(view);
        });
    }
}
