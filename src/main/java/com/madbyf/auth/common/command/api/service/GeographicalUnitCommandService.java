package com.madbyf.auth.common.command.api.service;

import com.madbyf.auth.common.command.api.command.GeographicalUnitCommand;
import com.madbyf.auth.common.utils.enums.GeographicalUnitType;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

@Service
public class GeographicalUnitCommandService {

    private final CommandGateway commandGateway;

    public GeographicalUnitCommandService(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public void create(
            UUID unitId,
            UUID parentId,
            GeographicalUnitType type,
            String code,
            String name,
            String countryCode) {
        commandGateway.sendAndWait(
                new GeographicalUnitCommand.Create(unitId, parentId, type, code, name, countryCode));
    }

    public void verify(UUID unitId) {
        commandGateway.sendAndWait(new GeographicalUnitCommand.Verify(unitId));
    }

    public void reject(UUID unitId, String reason) {
        commandGateway.sendAndWait(new GeographicalUnitCommand.Reject(unitId, reason));
    }

    public void retire(UUID unitId) {
        commandGateway.sendAndWait(new GeographicalUnitCommand.Retire(unitId));
    }
}
