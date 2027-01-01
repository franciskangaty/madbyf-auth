package com.madbyf.auth.user.query.projection.account;

import com.madbyf.auth.user.command.domain.event.AccountEvent;
import com.madbyf.auth.user.query.model.AccountView;
import com.madbyf.auth.user.query.repository.AccountViewRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.AllowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;

/** Replayable read model for accounts. */
@Component
@ProcessingGroup("user-account-projection")
@AllowReplay
public class AccountProjection {

    private final AccountViewRepository repository;

    public AccountProjection(AccountViewRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(AccountEvent.Registered event) {
        repository.save(AccountView.registered(event.accountId()));
    }

    @EventHandler
    public void on(AccountEvent.DefaultProfileChanged event) {
        repository.findById(event.accountId()).ifPresent(view -> {
            view.defaultProfileChanged(event);
            repository.save(view);
        });
    }

    @EventHandler
    public void on(AccountEvent.DefaultUsernameChanged event) {
        repository.findById(event.accountId()).ifPresent(view -> {
            view.defaultUsernameChanged(event);
            repository.save(view);
        });
    }

    @EventHandler
    public void on(AccountEvent.DefaultContactChanged event) {
        repository.findById(event.accountId()).ifPresent(view -> {
            view.defaultContactChanged(event);
            repository.save(view);
        });
    }

    @EventHandler
    public void on(AccountEvent.DefaultAddressChanged event) {
        repository.findById(event.accountId()).ifPresent(view -> {
            view.defaultAddressChanged(event);
            repository.save(view);
        });
    }

    @EventHandler
    public void on(AccountEvent.Suspended event) {
        update(event.accountId(), AccountView::suspend);
    }

    @EventHandler
    public void on(AccountEvent.Activated event) {
        update(event.accountId(), AccountView::activate);
    }

    @EventHandler
    public void on(AccountEvent.Closed event) {
        update(event.accountId(), AccountView::close);
    }

    @ResetHandler
    public void reset() {
        repository.deleteAllInBatch();
    }

    private void update(java.util.UUID accountId, java.util.function.Consumer<AccountView> change) {
        repository.findById(accountId).ifPresent(view -> {
            change.accept(view);
            repository.save(view);
        });
    }
}
