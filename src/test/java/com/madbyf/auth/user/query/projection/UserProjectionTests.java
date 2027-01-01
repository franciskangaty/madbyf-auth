package com.madbyf.auth.user.query.projection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.madbyf.auth.user.command.domain.event.AccountEvent;
import com.madbyf.auth.user.command.domain.event.ProfileEvent;
import com.madbyf.auth.user.query.model.AccountView;
import com.madbyf.auth.user.query.model.ProfileView;
import com.madbyf.auth.user.query.model.UserRegistrationView;
import com.madbyf.auth.user.query.projection.account.AccountProjection;
import com.madbyf.auth.user.query.projection.profile.ProfileProjection;
import com.madbyf.auth.user.query.projection.registration.UserRegistrationProjection;
import com.madbyf.auth.user.query.repository.AccountViewRepository;
import com.madbyf.auth.user.query.repository.ProfileViewRepository;
import com.madbyf.auth.user.query.repository.UserRegistrationViewRepository;
import com.madbyf.auth.user.saga.domain.event.UserRegistrationEvent;
import com.madbyf.auth.user.utils.enums.AccountStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class UserProjectionTests {

    @Test
    void accountProjectionTracksDefaultsAndLifecycle() {
        UUID accountId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        AccountViewRepository repository = mock(AccountViewRepository.class);
        AccountView view = AccountView.registered(accountId);
        when(repository.findById(accountId)).thenReturn(Optional.of(view));
        var projection = new AccountProjection(repository);

        projection.on(new AccountEvent.Registered(accountId));
        verify(repository).save(org.mockito.ArgumentMatchers.any(AccountView.class));

        projection.on(new AccountEvent.DefaultProfileChanged(accountId, profileId));
        projection.on(new AccountEvent.DefaultUsernameChanged(accountId, "alex"));
        projection.on(new AccountEvent.DefaultContactChanged(accountId, "alex@example.com"));
        projection.on(new AccountEvent.DefaultAddressChanged(accountId, "key-1"));
        projection.on(new AccountEvent.Suspended(accountId, "reason"));

        assertThat(view.getDefaultProfileId()).isEqualTo(profileId);
        assertThat(view.getDefaultUsername()).isEqualTo("alex");
        assertThat(view.getDefaultContact()).isEqualTo("alex@example.com");
        assertThat(view.getDefaultAddress()).isEqualTo("key-1");
        assertThat(view.getStatus()).isEqualTo(AccountStatus.SUSPENDED);
    }

    @Test
    void profileProjectionUpdatesBusinessStateAndDefaultFlag() {
        UUID accountId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        ProfileViewRepository repository = mock(ProfileViewRepository.class);
        ProfileView profile = ProfileView.created(new ProfileEvent.Created(profileId, accountId, "Alex"));
        when(repository.findById(profileId)).thenReturn(Optional.of(profile));
        when(repository.findByAccountId(accountId)).thenReturn(List.of(profile));
        var projection = new ProfileProjection(repository);

        projection.on(new ProfileEvent.Created(profileId, accountId, "Alex"));
        projection.on(new ProfileEvent.DetailsUpdated(profileId, "Alex K", "Bio"));
        projection.on(new ProfileEvent.Suspended(profileId));
        projection.on(new AccountEvent.DefaultProfileChanged(accountId, profileId));

        assertThat(profile.getDisplayName()).isEqualTo("Alex K");
        assertThat(profile.getBio()).isEqualTo("Bio");
        assertThat(profile.isDefaultProfile()).isTrue();
    }

    @Test
    void registrationProjectionTracksFailureAndEnd() {
        UUID processId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        UserRegistrationViewRepository repository = mock(UserRegistrationViewRepository.class);
        UserRegistrationView view = UserRegistrationView.started(processId, accountId);
        when(repository.findById(processId)).thenReturn(Optional.of(view));
        var projection = new UserRegistrationProjection(repository);

        projection.on(new UserRegistrationEvent.Started(
                processId, accountId, UUID.randomUUID(), "alex", "a@b.c", "EMAIL", "k", UUID.randomUUID(),
                "l", null, null, "c", List.of("a")));
        projection.on(new UserRegistrationEvent.StepFailed(processId, "a", "boom"));
        projection.on(new UserRegistrationEvent.Ended(processId, "FAILED"));

        assertThat(view.getStatus()).isEqualTo("FAILED");
        assertThat(view.getFailedStep()).isEqualTo("a");
        assertThat(view.getFailureReason()).isEqualTo("boom");
        verify(repository, org.mockito.Mockito.times(3))
                .save(org.mockito.ArgumentMatchers.any(UserRegistrationView.class));
    }
}
