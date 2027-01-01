package com.madbyf.auth.common.command.api.service;

import com.madbyf.auth.common.command.api.command.AddressCommand;
import com.madbyf.auth.common.command.domain.exception.GeographicalUnitNotVerifiedException;
import com.madbyf.auth.common.query.repository.GeographicalUnitViewRepository;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.utils.enums.VerificationState;
import com.madbyf.auth.common.utils.service.AddressNormalizer;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

@Service
public class AddressCommandService {

    private final CommandGateway commandGateway;
    private final AddressNormalizer normalizer;
    private final GeographicalUnitViewRepository geographicalUnits;

    public AddressCommandService(
            CommandGateway commandGateway,
            AddressNormalizer normalizer,
            GeographicalUnitViewRepository geographicalUnits) {
        this.commandGateway = commandGateway;
        this.normalizer = normalizer;
        this.geographicalUnits = geographicalUnits;
    }

    public String add(
            OwnerType ownerType,
            UUID ownerId,
            UUID geographicalUnitId,
            String line1,
            String line2,
            String postalCode,
            String city) {
        var unit = geographicalUnits.findById(geographicalUnitId).orElse(null);
        if (unit == null || unit.getVerificationState() != VerificationState.VERIFIED) {
            throw new GeographicalUnitNotVerifiedException(geographicalUnitId);
        }
        String key = normalizer.key(geographicalUnitId, postalCode, city, line1, line2);
        commandGateway.sendAndWait(new AddressCommand.Add(
                key, ownerType, ownerId, geographicalUnitId, line1, line2, postalCode, city));
        return key;
    }

    public void verify(String addressKey, OwnerType ownerType, UUID ownerId) {
        commandGateway.sendAndWait(new AddressCommand.Verify(addressKey, ownerType, ownerId));
    }

    public void remove(String addressKey, OwnerType ownerType, UUID ownerId) {
        commandGateway.sendAndWait(new AddressCommand.Remove(addressKey, ownerType, ownerId));
    }
}
