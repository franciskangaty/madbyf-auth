package com.madbyf.auth.common.query.projection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.madbyf.auth.common.command.domain.event.AddressEvent;
import com.madbyf.auth.common.command.domain.event.ContactEvent;
import com.madbyf.auth.common.command.domain.event.GeographicalUnitEvent;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.command.domain.event.UsernameEvent;
import com.madbyf.auth.common.query.model.AddressView;
import com.madbyf.auth.common.query.model.ContactView;
import com.madbyf.auth.common.query.model.GeographicalUnitView;
import com.madbyf.auth.common.query.model.UsernameView;
import com.madbyf.auth.common.query.projection.address.AddressProjection;
import com.madbyf.auth.common.query.projection.contact.ContactProjection;
import com.madbyf.auth.common.query.projection.geographicalunit.GeographicalUnitProjection;
import com.madbyf.auth.common.query.projection.username.UsernameProjection;
import com.madbyf.auth.common.query.repository.AddressViewRepository;
import com.madbyf.auth.common.query.repository.ContactViewRepository;
import com.madbyf.auth.common.query.repository.GeographicalUnitViewRepository;
import com.madbyf.auth.common.query.repository.UsernameViewRepository;
import com.madbyf.auth.common.utils.enums.GeographicalUnitType;
import com.madbyf.auth.common.utils.enums.VerificationState;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CommonProjectionTests {

    @Test
    void usernameProjectionTracksReservationAndAssignment() {
        UsernameViewRepository repository = mock(UsernameViewRepository.class);
        UUID owner = UUID.randomUUID();
        UsernameView view = UsernameView.reserved("alex", OwnerType.ACCOUNT, owner, Instant.now());
        UUID viewId = UsernameView.idFor("alex", OwnerType.ACCOUNT, owner);
        when(repository.findById(viewId)).thenReturn(Optional.of(view));
        var projection = new UsernameProjection(repository);

        projection.on(new UsernameEvent.Reserved("alex", OwnerType.ACCOUNT, owner, Instant.now()));
        projection.on(new UsernameEvent.Assigned("alex", OwnerType.ACCOUNT, owner));

        verify(repository).save(view);
        assertThat(view.getVerificationState()).isEqualTo(VerificationState.VERIFIED);
    }

    @Test
    void contactProjectionTracksVerification() {
        ContactViewRepository repository = mock(ContactViewRepository.class);
        UUID owner = UUID.randomUUID();
        ContactView view = ContactView.reserved("alex@example.com", "EMAIL", OwnerType.ACCOUNT, owner, Instant.now());
        when(repository.findById(ContactView.idFor("alex@example.com", OwnerType.ACCOUNT, owner)))
                .thenReturn(Optional.of(view));
        var projection = new ContactProjection(repository);

        projection.on(new ContactEvent.Verified("alex@example.com", OwnerType.ACCOUNT, owner));

        assertThat(view.getVerificationState()).isEqualTo(VerificationState.VERIFIED);
    }

    @Test
    void addressProjectionTracksVerification() {
        AddressViewRepository repository = mock(AddressViewRepository.class);
        UUID owner = UUID.randomUUID();
        UUID unit = UUID.randomUUID();
        AddressView view = AddressView.added("key-1", OwnerType.ACCOUNT, owner, unit, "line", null, "001", "Kigali");
        when(repository.findById(AddressView.idFor("key-1", OwnerType.ACCOUNT, owner))).thenReturn(Optional.of(view));
        var projection = new AddressProjection(repository);

        projection.on(new AddressEvent.Verified("key-1", OwnerType.ACCOUNT, owner));

        assertThat(view.getVerificationState()).isEqualTo(VerificationState.VERIFIED);
    }

    @Test
    void geographicalUnitProjectionRequiresVerificationForUse() {
        GeographicalUnitViewRepository repository = mock(GeographicalUnitViewRepository.class);
        UUID unitId = UUID.randomUUID();
        GeographicalUnitView view = GeographicalUnitView.created(
                unitId, null, GeographicalUnitType.CITY, "KGL", "Kigali", "RW");
        when(repository.findById(unitId)).thenReturn(Optional.of(view));
        var projection = new GeographicalUnitProjection(repository);

        projection.on(new GeographicalUnitEvent.Created(
                unitId, null, GeographicalUnitType.CITY, "KGL", "Kigali", "RW"));
        assertThat(view.getVerificationState()).isEqualTo(VerificationState.PENDING_VERIFICATION);
        projection.on(new GeographicalUnitEvent.Verified(unitId));
        assertThat(view.getVerificationState()).isEqualTo(VerificationState.VERIFIED);
    }
}
