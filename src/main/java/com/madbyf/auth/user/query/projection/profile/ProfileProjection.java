package com.madbyf.auth.user.query.projection.profile;

import com.madbyf.auth.user.command.domain.event.AccountEvent;
import com.madbyf.auth.user.command.domain.event.ProfileEvent;
import com.madbyf.auth.user.query.model.ProfileView;
import com.madbyf.auth.user.query.repository.ProfileViewRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.AllowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;

/** Replayable read model for profiles and account default profile flags. */
@Component
@ProcessingGroup("user-profile-projection")
@AllowReplay
public class ProfileProjection {

    private final ProfileViewRepository repository;

    public ProfileProjection(ProfileViewRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(ProfileEvent.Created event) {
        repository.save(ProfileView.created(event));
    }

    @EventHandler
    public void on(ProfileEvent.DetailsUpdated event) {
        repository.findById(event.profileId()).ifPresent(view -> {
            view.detailsUpdated(event);
            repository.save(view);
        });
    }

    @EventHandler
    public void on(ProfileEvent.Suspended event) {
        update(event.profileId(), ProfileView::suspend);
    }

    @EventHandler
    public void on(ProfileEvent.Activated event) {
        update(event.profileId(), ProfileView::activate);
    }

    @EventHandler
    public void on(ProfileEvent.Closed event) {
        update(event.profileId(), ProfileView::close);
    }

    @EventHandler
    public void on(AccountEvent.DefaultProfileChanged event) {
        var profiles = repository.findByAccountId(event.accountId());
        for (ProfileView profile : profiles) {
            profile.markDefault(profile.getId().equals(event.profileId()));
        }
        repository.saveAll(profiles);
    }

    @ResetHandler
    public void reset() {
        repository.deleteAllInBatch();
    }

    private void update(java.util.UUID id, java.util.function.Consumer<ProfileView> change) {
        repository.findById(id).ifPresent(view -> {
            change.accept(view);
            repository.save(view);
        });
    }
}
