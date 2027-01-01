package com.madbyf.auth.common.query.projection.geographicalunit;

import com.madbyf.auth.common.command.domain.event.GeographicalUnitEvent;
import com.madbyf.auth.common.query.model.GeographicalUnitView;
import com.madbyf.auth.common.query.repository.GeographicalUnitViewRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.AllowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;

/** Replayable read model for geographical units and verification state. */
@Component
@ProcessingGroup("common-geographical-unit-projection")
@AllowReplay
public class GeographicalUnitProjection {

    private final GeographicalUnitViewRepository repository;

    public GeographicalUnitProjection(GeographicalUnitViewRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(GeographicalUnitEvent.Created event) {
        repository.save(GeographicalUnitView.created(
                event.unitId(),
                event.parentId(),
                event.type(),
                event.code(),
                event.name(),
                event.countryCode()));
    }

    @EventHandler
    public void on(GeographicalUnitEvent.Verified event) {
        repository.findById(event.unitId()).ifPresent(view -> {
            view.verify();
            repository.save(view);
        });
    }

    @EventHandler
    public void on(GeographicalUnitEvent.Rejected event) {
        repository.findById(event.unitId()).ifPresent(view -> {
            view.reject();
            repository.save(view);
        });
    }

    @EventHandler
    public void on(GeographicalUnitEvent.Retired event) {
        repository.findById(event.unitId()).ifPresent(view -> {
            view.retire();
            repository.save(view);
        });
    }

    @ResetHandler
    public void reset() {
        repository.deleteAllInBatch();
    }
}
