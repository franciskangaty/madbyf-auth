package com.madbyf.auth.common.command.api.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.madbyf.auth.common.command.api.command.AddressCommand;
import com.madbyf.auth.common.command.domain.exception.GeographicalUnitNotVerifiedException;
import com.madbyf.auth.common.query.model.GeographicalUnitView;
import com.madbyf.auth.common.query.repository.GeographicalUnitViewRepository;
import com.madbyf.auth.common.utils.enums.GeographicalUnitType;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.utils.service.AddressNormalizer;
import java.util.Optional;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;

class AddressCommandServiceTest {

    @Test
    void rejectsUnverifiedGeographicalUnit() {
        CommandGateway gateway = mock(CommandGateway.class);
        GeographicalUnitViewRepository geo = mock(GeographicalUnitViewRepository.class);
        UUID unit = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        when(geo.findById(unit)).thenReturn(Optional.of(GeographicalUnitView.created(
                unit, null, GeographicalUnitType.CITY, "KGL", "Kigali", "RW")));

        var service = new AddressCommandService(gateway, new AddressNormalizer(), geo);

        assertThatThrownBy(() -> service.add(
                        OwnerType.ACCOUNT, owner, unit, "KG 1", null, "001", "Kigali"))
                .isInstanceOf(GeographicalUnitNotVerifiedException.class);
    }

    @Test
    void dispatchesAddressAddForVerifiedUnit() {
        CommandGateway gateway = mock(CommandGateway.class);
        GeographicalUnitViewRepository geo = mock(GeographicalUnitViewRepository.class);
        UUID unit = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        GeographicalUnitView view = GeographicalUnitView.created(
                unit, null, GeographicalUnitType.CITY, "KGL", "Kigali", "RW");
        view.verify();
        when(geo.findById(unit)).thenReturn(Optional.of(view));

        var service = new AddressCommandService(gateway, new AddressNormalizer(), geo);
        String key = service.add(OwnerType.ACCOUNT, owner, unit, "KG 1", null, "001", "Kigali");

        verify(gateway).sendAndWait(org.mockito.ArgumentMatchers.any(AddressCommand.Add.class));
    }
}
