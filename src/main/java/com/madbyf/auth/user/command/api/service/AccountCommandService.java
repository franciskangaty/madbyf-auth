package com.madbyf.auth.user.command.api.service;

import com.madbyf.auth.user.command.api.command.AccountCommand;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

@Service
public class AccountCommandService {

    private final CommandGateway commandGateway;

    public AccountCommandService(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public void register(UUID accountId) {
        commandGateway.sendAndWait(new AccountCommand.Register(accountId));
    }

    public void setDefaultProfile(UUID accountId, UUID profileId) {
        commandGateway.sendAndWait(new AccountCommand.LinkProfile(accountId, profileId));
        commandGateway.sendAndWait(new AccountCommand.SetDefaultProfile(accountId, profileId));
    }

    public void setDefaultUsername(UUID accountId, String username) {
        commandGateway.sendAndWait(new AccountCommand.LinkUsername(accountId, username));
        commandGateway.sendAndWait(new AccountCommand.SetDefaultUsername(accountId, username));
    }

    public void setDefaultContact(UUID accountId, String contactValue) {
        commandGateway.sendAndWait(new AccountCommand.LinkContact(accountId, contactValue));
        commandGateway.sendAndWait(new AccountCommand.SetDefaultContact(accountId, contactValue));
    }

    public void setDefaultAddress(UUID accountId, String addressKey) {
        commandGateway.sendAndWait(new AccountCommand.LinkAddress(accountId, addressKey));
        commandGateway.sendAndWait(new AccountCommand.SetDefaultAddress(accountId, addressKey));
    }

    public void suspend(UUID accountId, String reason) {
        commandGateway.sendAndWait(new AccountCommand.Suspend(accountId, reason));
    }

    public void activate(UUID accountId) {
        commandGateway.sendAndWait(new AccountCommand.Activate(accountId));
    }

    public void close(UUID accountId) {
        commandGateway.sendAndWait(new AccountCommand.Close(accountId));
    }
}
