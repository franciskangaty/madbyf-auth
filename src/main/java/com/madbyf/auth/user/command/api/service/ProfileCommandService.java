package com.madbyf.auth.user.command.api.service;

import com.madbyf.auth.user.command.api.command.ProfileCommand;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

@Service
public class ProfileCommandService {

    private final CommandGateway commandGateway;

    public ProfileCommandService(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public void create(UUID profileId, UUID accountId, String displayName) {
        commandGateway.sendAndWait(new ProfileCommand.Create(profileId, accountId, displayName));
    }

    public void updateDetails(UUID profileId, String displayName, String bio) {
        commandGateway.sendAndWait(new ProfileCommand.UpdateDetails(profileId, displayName, bio));
    }

    public void suspend(UUID profileId) {
        commandGateway.sendAndWait(new ProfileCommand.Suspend(profileId));
    }

    public void activate(UUID profileId) {
        commandGateway.sendAndWait(new ProfileCommand.Activate(profileId));
    }

    public void close(UUID profileId) {
        commandGateway.sendAndWait(new ProfileCommand.Close(profileId));
    }
}
