package com.madbyf.auth.common.command.api.service;

import com.madbyf.auth.common.command.api.command.UsernameCommand;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.utils.service.UsernameNormalizer;
import java.time.Instant;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

@Service
public class UsernameCommandService {

    private final CommandGateway commandGateway;
    private final UsernameNormalizer normalizer;

    public UsernameCommandService(CommandGateway commandGateway, UsernameNormalizer normalizer) {
        this.commandGateway = commandGateway;
        this.normalizer = normalizer;
    }

    public void reserve(String username, OwnerType ownerType, UUID ownerId, Instant expiresAt) {
        commandGateway.sendAndWait(new UsernameCommand.Reserve(
                normalizer.normalize(username), ownerType, ownerId, expiresAt));
    }

    public void assign(String username, OwnerType ownerType, UUID ownerId) {
        commandGateway.sendAndWait(
                new UsernameCommand.Assign(normalizer.normalize(username), ownerType, ownerId));
    }

    public void verify(String username, OwnerType ownerType, UUID ownerId) {
        commandGateway.sendAndWait(
                new UsernameCommand.Verify(normalizer.normalize(username), ownerType, ownerId));
    }

    public void release(String username, OwnerType ownerType, UUID ownerId) {
        commandGateway.sendAndWait(
                new UsernameCommand.Release(normalizer.normalize(username), ownerType, ownerId));
    }

    public void expire(String username, Instant deadline) {
        commandGateway.sendAndWait(new UsernameCommand.Expire(normalizer.normalize(username), deadline));
    }
}
